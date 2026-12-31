package com.alex.api.finance.receiptCompare.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 移动端「待处理」角标汇总：差异小票数、待绑/待补扣小票数、待归一明细数、待处理小票去重数。
 */
@Data
@ApiModel(value = "ReceiptPendingSummaryVo", description = "小票待处理汇总")
public class ReceiptPendingSummaryVo {

    @ApiModelProperty(value = "金额差异小票数")
    private long diffCount;

    @ApiModelProperty(value = "待绑定超市/待补扣小票数")
    private long pendingCount;

    @ApiModelProperty(value = "待归一明细数")
    private long unmatchedItemCount;

    @ApiModelProperty(value = "待处理小票去重数（DIFF/PENDING/含待归一明细的并集）")
    private long pendingReceiptCount;
}
