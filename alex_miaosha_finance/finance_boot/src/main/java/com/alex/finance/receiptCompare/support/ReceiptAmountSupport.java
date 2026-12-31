package com.alex.finance.receiptCompare.support;

import com.alex.api.finance.receiptCompare.vo.ReceiptOcrItemVo;
import com.alex.common.exception.SystemException;
import com.alex.common.utils.date.DateUtils;
import com.alex.finance.receiptCompare.service.impl.ReceiptProductServiceImp;
import lombok.Data;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;

/** 小票金额计算、状态机判定与时间解析（上传与纠错共用）。 */
public final class ReceiptAmountSupport {

    public static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    private ReceiptAmountSupport() {
    }

    public static ComputedItem computeItem(String rawName, String brand, String name, String spec,
                                           BigDecimal unitPrice, BigDecimal quantity,
                                           BigDecimal discount, BigDecimal amount, Integer isPurchased) {
        String finalRawName = StringUtils.hasText(rawName) ? rawName.trim()
                : (StringUtils.hasText(name) ? name.trim() : null);
        if (!StringUtils.hasText(finalRawName)) {
            throw SystemException.param("识别结果存在空商品名，请重试");
        }
        BigDecimal qty = quantity == null ? BigDecimal.ONE.setScale(3, RoundingMode.HALF_UP)
                : quantity.setScale(3, RoundingMode.HALF_UP);
        if (qty.signum() <= 0) {
            throw SystemException.param("商品数量必须大于 0：" + finalRawName);
        }
        BigDecimal disc = scale2(discount);
        if (disc.signum() < 0) {
            throw SystemException.param("逐项折扣不能为负数：" + finalRawName);
        }
        BigDecimal gross = amount;
        BigDecimal price = unitPrice;
        if (gross == null && price != null) {
            gross = scale2(price.multiply(qty));
        }
        if (gross == null) {
            gross = ZERO;
            price = ZERO;
        } else {
            gross = scale2(gross);
            if (price == null) {
                price = scale2(gross.divide(qty, 2, RoundingMode.HALF_UP));
            }
        }
        BigDecimal actual = scale2(gross.subtract(disc));
        if (actual.signum() < 0) {
            throw SystemException.param("逐项折扣不能大于折前小计：" + finalRawName);
        }
        return new ComputedItem(finalRawName, ReceiptProductServiceImp.normalize(brand),
                StringUtils.hasText(name) ? name.trim() : finalRawName,
                ReceiptProductServiceImp.normalize(spec),
                scale2(price), qty, disc, gross, actual,
                isPurchased == null ? 1 : isPurchased);
    }

    public static ComputedItem fromOcrItem(ReceiptOcrItemVo ocrItem, boolean priceTag) {
        return computeItem(
                firstNonBlank(ocrItem.getRawName(), ocrItem.getName()),
                ocrItem.getBrand(), ocrItem.getName(), ocrItem.getSpec(),
                ocrItem.getUnitPrice(), ocrItem.getQuantity(),
                ocrItem.getDiscount(), ocrItem.getAmount(), priceTag ? 0 : 1);
    }

    /** 超市未绑定优先 PENDING（高于 DIFF）；价签直接 OK；校验式 Σactual − orderDiscount ≈ payAmount。 */
    public static String determineCheckStatus(boolean priceTag, Long cardId, BigDecimal sumActual,
                                              BigDecimal orderDiscount, BigDecimal payAmount) {
        if (priceTag) {
            return ReceiptConstants.CHECK_STATUS_OK;
        }
        if (cardId == null) {
            return ReceiptConstants.CHECK_STATUS_PENDING;
        }
        BigDecimal expected = scale2(sumActual.subtract(orderDiscount));
        boolean matched = payAmount != null
                && expected.subtract(payAmount).abs().compareTo(ReceiptConstants.AMOUNT_TOLERANCE) <= 0;
        return matched ? ReceiptConstants.CHECK_STATUS_OK : ReceiptConstants.CHECK_STATUS_DIFF;
    }

    public static String resolvePayWay(String ocrPayWay, boolean hasCard, boolean priceTag) {
        if (priceTag) {
            return null;
        }
        if (ReceiptConstants.PAY_WAY_CARD.equals(ocrPayWay)
                || ReceiptConstants.PAY_WAY_CASH.equals(ocrPayWay)
                || ReceiptConstants.PAY_WAY_OTHER.equals(ocrPayWay)) {
            return ocrPayWay;
        }
        // 未识别出支付方式时有卡超市默认刷卡，现金超市默认现金
        return hasCard ? ReceiptConstants.PAY_WAY_CARD : ReceiptConstants.PAY_WAY_CASH;
    }

    public static String normalizeReceiptType(String receiptType) {
        if (!StringUtils.hasText(receiptType)) {
            return ReceiptConstants.RECEIPT_TYPE_PAPER;
        }
        String type = receiptType.trim().toUpperCase();
        Set<String> allowed = Set.of(
                ReceiptConstants.RECEIPT_TYPE_PAPER, ReceiptConstants.RECEIPT_TYPE_ELEC,
                ReceiptConstants.RECEIPT_TYPE_TAKEOUT, ReceiptConstants.RECEIPT_TYPE_PRICE_TAG);
        if (!allowed.contains(type)) {
            throw SystemException.param("不支持的小票类型：" + receiptType);
        }
        return type;
    }

    public static LocalDateTime parsePurchaseTime(String text) {
        if (!StringUtils.hasText(text)) {
            return DateUtils.now();
        }
        String value = text.trim().replace('/', '-');
        for (DateTimeFormatter formatter : List.of(
                DateUtils.FORMATTER_YYYY_MM_DD_HH_MM_SS,
                DateUtils.FORMATTER_YYYY_MM_DD_HH_MM,
                DateUtils.FORMATTER_YYYY_MM_DD)) {
            try {
                if (formatter == DateUtils.FORMATTER_YYYY_MM_DD) {
                    return LocalDate.parse(value, formatter).atStartOfDay();
                }
                return LocalDateTime.parse(value, formatter);
            } catch (Exception ignored) {
                // 尝试下一种常见时间格式
            }
        }
        return DateUtils.now();
    }

    public static BigDecimal scale2(BigDecimal value) {
        return value == null ? ZERO : value.setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal nvl2(BigDecimal value) {
        return value == null ? ZERO : scale2(value);
    }

    public static String firstNonBlank(String a, String b) {
        return StringUtils.hasText(a) ? a : b;
    }

    @Data
    public static class ComputedItem {
        private final String rawName;
        private final String brand;
        private final String name;
        private final String spec;
        private final BigDecimal unitPrice;
        private final BigDecimal quantity;
        private final BigDecimal discount;
        private final BigDecimal amount;
        private final BigDecimal actualAmount;
        private final Integer isPurchased;

        public ComputedItem(String rawName, String brand, String name, String spec,
                            BigDecimal unitPrice, BigDecimal quantity, BigDecimal discount,
                            BigDecimal amount, BigDecimal actualAmount, Integer isPurchased) {
            this.rawName = rawName;
            this.brand = brand;
            this.name = name;
            this.spec = spec;
            this.unitPrice = unitPrice;
            this.quantity = quantity;
            this.discount = discount;
            this.amount = amount;
            this.actualAmount = actualAmount;
            this.isPurchased = isPurchased;
        }
    }
}
