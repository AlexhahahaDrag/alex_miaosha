package com.alex.finance.receiptCompare.support;

import java.math.BigDecimal;

/** 小票比价模块常量与状态机取值。 */
public final class ReceiptConstants {

    private ReceiptConstants() {
    }

    public static final String RECEIPT_TYPE_PAPER = "PAPER";
    public static final String RECEIPT_TYPE_ELEC = "ELEC";
    public static final String RECEIPT_TYPE_TAKEOUT = "TAKEOUT";
    public static final String RECEIPT_TYPE_PRICE_TAG = "PRICE_TAG";

    public static final String PAY_WAY_CARD = "CARD";
    public static final String PAY_WAY_CASH = "CASH";
    public static final String PAY_WAY_OTHER = "OTHER";

    public static final String PAY_WAY_SOURCE_OCR = "OCR";
    public static final String PAY_WAY_SOURCE_DEFAULT = "DEFAULT";
    public static final String PAY_WAY_SOURCE_MANUAL = "MANUAL";

    public static final String CHECK_STATUS_OK = "OK";
    public static final String CHECK_STATUS_DIFF = "DIFF";
    public static final String CHECK_STATUS_PENDING = "PENDING";

    public static final String TXN_TYPE_INIT = "INIT";
    public static final String TXN_TYPE_RECHARGE = "RECHARGE";
    public static final String TXN_TYPE_CONSUME = "CONSUME";
    public static final String TXN_TYPE_REVERSE = "REVERSE";
    public static final String TXN_TYPE_ADJUST = "ADJUST";

    /** 金额校验容差：Σitems.actual_amount − order_discount ≈ payAmount。 */
    public static final BigDecimal AMOUNT_TOLERANCE = new BigDecimal("0.05");

    /** 原图最大 10MB，防止超大文件拖垮 OSS 与识图。 */
    public static final long MAX_IMAGE_BYTES = 10L * 1024 * 1024;

    /** 视觉模型压缩副本长边上限（像素）。 */
    public static final int COMPRESS_MAX_EDGE = 1600;

    /** 逻辑删除时偏移 image_hash 释放唯一键占用。 */
    public static final String DELETED_HASH_MARKER = "_del_";

    public static final String AI_BIZ_TYPE_RECEIPT_OCR = "receipt-ocr";
    public static final String AI_ENGINE_VISION = "sensenova";
}
