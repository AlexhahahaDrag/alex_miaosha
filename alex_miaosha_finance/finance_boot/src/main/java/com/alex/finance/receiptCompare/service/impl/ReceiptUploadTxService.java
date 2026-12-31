package com.alex.finance.receiptCompare.service.impl;

import com.alex.api.finance.receiptCompare.vo.ReceiptOcrItemVo;
import com.alex.api.finance.receiptCompare.vo.ReceiptOcrVo;
import com.alex.common.exception.SystemException;
import com.alex.common.utils.date.DateUtils;
import com.alex.finance.receiptCompare.entity.ReceiptInfo;
import com.alex.finance.receiptCompare.entity.ReceiptItemInfo;
import com.alex.finance.receiptCompare.entity.ReceiptMarketCardInfo;
import com.alex.finance.receiptCompare.entity.ReceiptProductAliasInfo;
import com.alex.finance.receiptCompare.entity.ReceiptProductInfo;
import com.alex.finance.receiptCompare.mapper.ReceiptInfoMapper;
import com.alex.finance.receiptCompare.mapper.ReceiptItemInfoMapper;
import com.alex.finance.receiptCompare.mapper.ReceiptProductAliasInfoMapper;
import com.alex.finance.receiptCompare.service.ReceiptMarketCardService;
import com.alex.finance.receiptCompare.service.ReceiptProductService;
import com.alex.finance.receiptCompare.support.ReceiptAmountSupport;
import com.alex.finance.receiptCompare.support.ReceiptAmountSupport.ComputedItem;
import com.alex.finance.receiptCompare.support.ReceiptConstants;
import com.alex.finance.receiptCompare.support.ReceiptDataScopeSupport;
import com.alex.finance.receiptCompare.support.ReceiptEntitySupport;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 独立事务 Bean：避免 ReceiptServiceImp 内部自调用导致 @Transactional 失效、
 * 进而使卡流水 MANDATORY 事务报错。
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ReceiptUploadTxService {

    private final ReceiptInfoMapper receiptMapper;
    private final ReceiptItemInfoMapper itemMapper;
    private final ReceiptProductAliasInfoMapper aliasMapper;
    private final ReceiptProductService productService;
    private final ReceiptMarketCardService cardService;
    private final ReceiptDataScopeSupport dataScopeSupport;

    @Transactional(rollbackFor = Exception.class)
    public void completeUpload(Long receiptId, Long userId, Long orgId, String receiptType,
                               Long explicitCardId, ReceiptOcrVo ocr, String ocrRaw) {
        ReceiptInfo receipt = receiptMapper.lockById(receiptId);
        if (receipt == null || !userId.equals(receipt.getUserId())) {
            throw SystemException.param("小票不存在或无权访问");
        }
        boolean priceTag = ReceiptConstants.RECEIPT_TYPE_PRICE_TAG.equals(receiptType);

        // 超市归一：显式绑定优先，其次 OCR 名称 + 别名匹配；未命中挂 PENDING
        Long cardId = explicitCardId;
        ReceiptMarketCardInfo card = null;
        if (cardId != null) {
            card = requireAccessibleCard(cardId, userId);
        } else if (StringUtils.hasText(ocr.getMarketName())) {
            card = cardService.resolveMarketCard(ocr.getMarketName(), userId);
            cardId = card == null ? null : card.getId();
        }

        List<ComputedItem> computed = new ArrayList<>();
        List<ReceiptOcrItemVo> ocrItems = priceTag ? List.of(ocr.getItems().get(0)) : ocr.getItems();
        for (ReceiptOcrItemVo ocrItem : ocrItems) {
            computed.add(ReceiptAmountSupport.fromOcrItem(ocrItem, priceTag));
        }
        Map<String, Long> productIds = resolveProductIds(computed, userId, orgId);

        LocalDateTime purchaseTime = ReceiptAmountSupport.parsePurchaseTime(ocr.getPurchaseTime());
        BigDecimal totalAmount = computed.stream()
                .map(ComputedItem::getAmount)
                .reduce(ReceiptAmountSupport.ZERO, BigDecimal::add);
        BigDecimal sumActual = computed.stream()
                .map(ComputedItem::getActualAmount)
                .reduce(ReceiptAmountSupport.ZERO, BigDecimal::add);
        BigDecimal orderDiscount = ReceiptAmountSupport.scale2(ocr.getOrderDiscount());
        BigDecimal payAmount = priceTag ? ReceiptAmountSupport.ZERO
                : (ocr.getPayAmount() != null ? ReceiptAmountSupport.scale2(ocr.getPayAmount())
                    : ReceiptAmountSupport.scale2(sumActual.subtract(orderDiscount)));

        boolean hasCard = card != null && card.getHasCard() != null && card.getHasCard() == 1;
        String payWay = ReceiptAmountSupport.resolvePayWay(ocr.getPayWay(), hasCard, priceTag);
        String payWaySource = priceTag || !StringUtils.hasText(ocr.getPayWay())
                ? ReceiptConstants.PAY_WAY_SOURCE_DEFAULT : ReceiptConstants.PAY_WAY_SOURCE_OCR;
        String checkStatus = ReceiptAmountSupport.determineCheckStatus(
                priceTag, cardId, sumActual, orderDiscount, payAmount);

        LocalDateTime now = DateUtils.now();
        for (ComputedItem item : computed) {
            itemMapper.insert(toItemEntity(item, productIds.get(item.getRawName()),
                    receiptId, userId, orgId, now));
        }
        receipt.setMarketCardId(cardId)
                .setPurchaseTime(purchaseTime)
                .setTotalAmount(totalAmount)
                .setOrderDiscount(orderDiscount)
                .setPayAmount(payAmount)
                .setPayWay(payWay)
                .setPayWaySource(payWaySource)
                .setCheckStatus(checkStatus)
                .setOcrRaw(ocrRaw);
        ReceiptEntitySupport.touch(receipt, userId, now);
        receiptMapper.updateById(receipt);

        deductIfEligible(receipt, card, userId);
    }

    /** 须在调用方事务内执行（卡流水为 MANDATORY 传播）。 */
    public void deductIfEligible(ReceiptInfo receipt, ReceiptMarketCardInfo card, Long userId) {
        if (!ReceiptConstants.CHECK_STATUS_OK.equals(receipt.getCheckStatus())
                || ReceiptConstants.RECEIPT_TYPE_PRICE_TAG.equals(receipt.getReceiptType())
                || card == null || card.getHasCard() == null || card.getHasCard() != 1
                || !ReceiptConstants.PAY_WAY_CARD.equals(receipt.getPayWay())
                || receipt.getPayAmount() == null || receipt.getPayAmount().signum() <= 0) {
            return;
        }
        boolean deducted = cardService.applyCardTxn(card.getId(), userId,
                ReceiptConstants.TXN_TYPE_CONSUME, receipt.getPayAmount().negate(),
                receipt.getId(), "小票消费扣减");
        if (!deducted) {
            // 余额不足：挂起不扣卡并留痕，页面提示充值/校正后再补扣
            LocalDateTime now = DateUtils.now();
            receipt.setCheckStatus(ReceiptConstants.CHECK_STATUS_PENDING);
            ReceiptEntitySupport.touch(receipt, userId, now);
            receiptMapper.updateById(receipt);
        }
    }

    private ReceiptMarketCardInfo requireAccessibleCard(Long cardId, Long userId) {
        com.alex.api.finance.receiptCompare.vo.MarketCardVo vo = cardService.getCard(cardId);
        if (vo == null) {
            throw SystemException.param("超市购物卡不存在或无权访问");
        }
        ReceiptMarketCardInfo card = new ReceiptMarketCardInfo();
        org.springframework.beans.BeanUtils.copyProperties(vo, card);
        if (!userId.equals(card.getUserId())) {
            throw com.alex.common.exception.UserException.forbidden("无权使用该超市购物卡");
        }
        return card;
    }

    /** 别名命中 → 挂 productId；否则 brand+name+spec 精确命中全局商品库才自动挂并沉淀别名；绝不自动新建商品。 */
    private Map<String, Long> resolveProductIds(List<ComputedItem> items, Long userId, Long orgId) {
        Map<String, Long> result = new HashMap<>();
        if (items.isEmpty()) {
            return result;
        }
        List<String> rawNames = items.stream().map(ComputedItem::getRawName).distinct().toList();
        Map<String, Long> aliasMap = new HashMap<>();
        for (ReceiptProductAliasInfo alias : aliasMapper.findByUserAndRawNames(userId, rawNames)) {
            aliasMap.putIfAbsent(alias.getRawName(), alias.getProductId());
        }
        Map<String, Long> tripleCache = new HashMap<>();
        LocalDateTime now = DateUtils.now();
        for (ComputedItem item : items) {
            if (result.containsKey(item.getRawName())) {
                continue;
            }
            Long aliasProductId = aliasMap.get(item.getRawName());
            if (aliasProductId != null) {
                result.put(item.getRawName(), aliasProductId);
                continue;
            }
            String key = item.getBrand() + "\u0000" + item.getName() + "\u0000" + item.getSpec();
            if (!tripleCache.containsKey(key)) {
                ReceiptProductInfo product = productService.findByTriple(
                        item.getBrand(), item.getName(), item.getSpec());
                tripleCache.put(key, product == null ? null : product.getId());
            }
            Long productId = tripleCache.get(key);
            if (productId != null) {
                result.put(item.getRawName(), productId);
                ReceiptProductAliasInfo alias = new ReceiptProductAliasInfo();
                alias.setOrgId(orgId)
                        .setUserId(userId)
                        .setRawName(item.getRawName())
                        .setProductId(productId);
                ReceiptEntitySupport.init(alias, userId, now);
                aliasMapper.insertIgnore(alias);
            }
        }
        return result;
    }

    private ReceiptItemInfo toItemEntity(ComputedItem item, Long productId, Long receiptId,
                                         Long userId, Long orgId, LocalDateTime now) {
        ReceiptItemInfo entity = new ReceiptItemInfo();
        entity.setOrgId(orgId)
                .setUserId(userId)
                .setReceiptId(receiptId)
                .setProductId(productId)
                .setRawName(item.getRawName())
                .setUnitPrice(item.getUnitPrice())
                .setQuantity(item.getQuantity())
                .setDiscount(item.getDiscount())
                .setAmount(item.getAmount())
                .setActualAmount(item.getActualAmount())
                .setIsPurchased(item.getIsPurchased());
        return ReceiptEntitySupport.init(entity, userId, now);
    }
}
