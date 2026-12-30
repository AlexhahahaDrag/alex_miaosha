package com.alex.api.user.message;

/**
 * 系统消息中心共享常量（消息生产方与消费方共用）
 */
public final class MessageConstants {

    private MessageConstants() {
    }

    public static final String MSG_TYPE_SYSTEM = "SYSTEM";
    public static final String MSG_TYPE_GIFT_EVENT = "GIFT_EVENT";
    public static final String MSG_TYPE_COUPON_EXPIRE = "COUPON_EXPIRE";
    public static final String MSG_TYPE_CARD_EXPIRE = "CARD_EXPIRE";
    public static final String MSG_TYPE_GIFT_RETURN = "GIFT_RETURN";
    public static final String MSG_TYPE_BUDGET = "BUDGET";

    public static final String SUB_TYPE_WELCOME = "WELCOME";
    public static final String SUB_TYPE_ANNOUNCE = "ANNOUNCE";
    public static final String SUB_TYPE_D_DAY = "D_DAY";
    public static final String SUB_TYPE_D_MINUS_1 = "D_MINUS_1";
    public static final String SUB_TYPE_D_MINUS_3 = "D_MINUS_3";
    public static final String SUB_TYPE_IMBALANCE = "IMBALANCE";
    public static final String SUB_TYPE_EVENT_RETURN = "EVENT_RETURN";
    public static final String SUB_TYPE_BUDGET_OVER = "BUDGET_OVER";
    public static final String SUB_TYPE_BUDGET_WARN = "BUDGET_WARN";

    public static final String PRIORITY_HIGH = "HIGH";
    public static final String PRIORITY_MEDIUM = "MEDIUM";
    public static final String PRIORITY_NORMAL = "NORMAL";

    public static final String BIZ_TYPE_SYSTEM = "SYSTEM";
    public static final String BIZ_TYPE_GIFT_EVENT = "GIFT_EVENT";
    public static final String BIZ_TYPE_COUPON = "COUPON";
    public static final String BIZ_TYPE_ACCOUNT_RECORD = "ACCOUNT_RECORD";
    public static final String BIZ_TYPE_PREPAID_CARD = "PREPAID_CARD";
    public static final String BIZ_TYPE_GIFT_RETURN = "GIFT_RETURN";
    public static final String BIZ_TYPE_BUDGET = "BUDGET";

    public static final String JUMP_GIFT_EVENT = "/finance/gift/event";
    public static final String JUMP_COUPON = "/cpn-coupon/cpn-coupon-info";
    public static final String JUMP_ACCOUNT_RECORD = "/finance/accountRecordInfo";
    public static final String JUMP_PREPAID_CARD = "/selfFinance/prepaidCardInfoT";
    public static final String JUMP_GIFT_ANALYSIS = "/finance/gift/analysis";
    public static final String JUMP_BUDGET_MANAGE = "/finance/financeManager";
}
