package com.alex.finance.receiptCompare;

import com.alex.common.exception.SystemException;
import com.alex.finance.receiptCompare.support.ReceiptAmountSupport;
import com.alex.finance.receiptCompare.support.ReceiptAmountSupport.ComputedItem;
import com.alex.finance.receiptCompare.support.ReceiptConstants;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReceiptAmountSupportTest {

    @Test
    void computeItem_should_fill_amount_and_actual_amount() {
        ComputedItem item = ReceiptAmountSupport.computeItem(
                "  伊利纯牛奶  ", "伊利", "纯牛奶", "250ml",
                new BigDecimal("3.50"), new BigDecimal("2.000"),
                new BigDecimal("1.00"), null, 1);
        assertEquals("伊利纯牛奶", item.getRawName());
        assertEquals("伊利", item.getBrand());
        assertEquals("250ml", item.getSpec());
        assertEquals(0, new BigDecimal("7.00").compareTo(item.getAmount()));
        assertEquals(0, new BigDecimal("6.00").compareTo(item.getActualAmount()));
    }

    @Test
    void computeItem_should_reverse_unit_price_when_amount_present() {
        ComputedItem item = ReceiptAmountSupport.computeItem(
                "散装苹果", "", "苹果", "",
                null, new BigDecimal("1.500"),
                BigDecimal.ZERO, new BigDecimal("9.00"), 1);
        assertEquals(0, new BigDecimal("6.00").compareTo(item.getUnitPrice()));
        assertEquals(0, new BigDecimal("9.00").compareTo(item.getAmount()));
    }

    @Test
    void computeItem_should_reject_negative_quantity_or_discount_over_amount() {
        assertThrows(SystemException.class, () -> ReceiptAmountSupport.computeItem(
                "苹果", "", "苹果", "", new BigDecimal("5"), BigDecimal.ZERO,
                BigDecimal.ZERO, null, 1));
        assertThrows(SystemException.class, () -> ReceiptAmountSupport.computeItem(
                "苹果", "", "苹果", "", new BigDecimal("5"), BigDecimal.ONE,
                new BigDecimal("6"), null, 1));
    }

    @Test
    void determineCheckStatus_should_prioritize_pending_over_diff() {
        assertEquals(ReceiptConstants.CHECK_STATUS_PENDING,
                ReceiptAmountSupport.determineCheckStatus(false, null,
                        new BigDecimal("10.00"), BigDecimal.ZERO, new BigDecimal("999.00")));
        assertEquals(ReceiptConstants.CHECK_STATUS_DIFF,
                ReceiptAmountSupport.determineCheckStatus(false, 1L,
                        new BigDecimal("10.00"), BigDecimal.ZERO, new BigDecimal("9.00")));
        // 含整单满减 2 元：Σactual(10) − orderDiscount(2) = 8 = payAmount
        assertEquals(ReceiptConstants.CHECK_STATUS_OK,
                ReceiptAmountSupport.determineCheckStatus(false, 1L,
                        new BigDecimal("10.00"), new BigDecimal("2.00"), new BigDecimal("8.00")));
        // 容差 0.05 内仍判 OK
        assertEquals(ReceiptConstants.CHECK_STATUS_OK,
                ReceiptAmountSupport.determineCheckStatus(false, 1L,
                        new BigDecimal("10.00"), BigDecimal.ZERO, new BigDecimal("10.04")));
        // 价签不进消费校验
        assertEquals(ReceiptConstants.CHECK_STATUS_OK,
                ReceiptAmountSupport.determineCheckStatus(true, null,
                        BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO));
    }

    @Test
    void resolvePayWay_should_default_by_card_flag() {
        assertEquals(ReceiptConstants.PAY_WAY_CARD,
                ReceiptAmountSupport.resolvePayWay(null, true, false));
        assertEquals(ReceiptConstants.PAY_WAY_CASH,
                ReceiptAmountSupport.resolvePayWay(null, false, false));
        assertEquals(ReceiptConstants.PAY_WAY_CASH,
                ReceiptAmountSupport.resolvePayWay("CASH", true, false));
        assertNull(ReceiptAmountSupport.resolvePayWay("CARD", true, true));
    }

    @Test
    void parsePurchaseTime_should_support_common_formats() {
        assertEquals(LocalDateTime.of(2026, 12, 31, 9, 30, 0),
                ReceiptAmountSupport.parsePurchaseTime("2026-12-31 09:30:00"));
        assertEquals(LocalDateTime.of(2026, 12, 31, 9, 30, 0),
                ReceiptAmountSupport.parsePurchaseTime("2026/12/31 09:30"));
        assertEquals(LocalDateTime.of(2026, 12, 31, 0, 0, 0),
                ReceiptAmountSupport.parsePurchaseTime("2026-12-31"));
    }

    @Test
    void normalizeReceiptType_should_whitelist() {
        assertEquals(ReceiptConstants.RECEIPT_TYPE_PRICE_TAG,
                ReceiptAmountSupport.normalizeReceiptType("price_tag"));
        assertEquals(ReceiptConstants.RECEIPT_TYPE_PAPER,
                ReceiptAmountSupport.normalizeReceiptType(null));
        assertThrows(SystemException.class,
                () -> ReceiptAmountSupport.normalizeReceiptType("UNKNOWN"));
    }
}
