package com.alex.api.finance.receiptCompare.vo;

import com.alex.common.config.Long2StringSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@ApiModel(value = "PendingItemVo", description = "待归一商品明细")
public class PendingItemVo {

    @JsonSerialize(using = Long2StringSerializer.class)
    @ApiModelProperty(value = "小票ID")
    private Long receiptId;

    @JsonSerialize(using = Long2StringSerializer.class)
    @ApiModelProperty(value = "明细ID")
    private Long itemId;

    @ApiModelProperty(value = "小票原文名")
    private String rawName;

    @ApiModelProperty(value = "单价")
    private BigDecimal unitPrice;

    @ApiModelProperty(value = "小票类型")
    private String receiptType;

    @ApiModelProperty(value = "购买时间")
    private LocalDateTime purchaseTime;
}
