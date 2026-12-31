package com.alex.api.finance.receiptCompare.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel(value = "ReceiptOcrItemVo", description = "小票识别明细契约")
public class ReceiptOcrItemVo {

    @ApiModelProperty(value = "小票原文名")
    private String rawName;

    @ApiModelProperty(value = "品牌或null")
    private String brand;

    @ApiModelProperty(value = "商品名")
    private String name;

    @ApiModelProperty(value = "规格或null")
    private String spec;

    @ApiModelProperty(value = "单价")
    private BigDecimal unitPrice;

    @ApiModelProperty(value = "数量")
    private BigDecimal quantity;

    @ApiModelProperty(value = "逐项折扣金额")
    private BigDecimal discount;

    @ApiModelProperty(value = "折前小计")
    private BigDecimal amount;
}
