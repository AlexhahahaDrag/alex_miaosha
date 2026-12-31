package com.alex.api.finance.receiptCompare.query;

import com.alex.common.config.Long2StringSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@ApiModel(value = "ReceiptQuery", description = "小票分页查询条件")
public class ReceiptQuery {

    @JsonSerialize(using = Long2StringSerializer.class)
    @ApiModelProperty(value = "超市卡ID")
    private Long marketCardId;

    @ApiModelProperty(value = "PAPER/ELEC/TAKEOUT/PRICE_TAG")
    private String receiptType;

    @ApiModelProperty(value = "OK/DIFF/PENDING")
    private String checkStatus;

    @ApiModelProperty(value = "购买开始时间")
    private LocalDateTime startTime;

    @ApiModelProperty(value = "购买结束时间")
    private LocalDateTime endTime;

    @ApiModelProperty(value = "超市名/备注关键字")
    private String keyword;

    @ApiModelProperty(value = "仅查待处理小票（DIFF/PENDING/含待归一明细）")
    private Boolean pendingOnly;
}
