package com.alex.api.finance.receiptCompare.query;

import com.alex.common.config.Long2StringSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
@ApiModel(value = "ReceiptItemUpdateReq", description = "小票明细纠错项")
public class ReceiptItemUpdateReq {

    @JsonSerialize(using = Long2StringSerializer.class)
    @ApiModelProperty(value = "已有明细ID；为空表示新增")
    private Long id;

    @JsonSerialize(using = Long2StringSerializer.class)
    @ApiModelProperty(value = "标准商品ID")
    private Long productId;

    @ApiModelProperty(value = "小票原文名")
    private String rawName;

    @ApiModelProperty(value = "单价")
    private BigDecimal unitPrice;

    @ApiModelProperty(value = "数量")
    private BigDecimal quantity;

    @ApiModelProperty(value = "逐项折扣金额")
    private BigDecimal discount;

    @ApiModelProperty(value = "折前小计；缺失单价时由后端反推")
    private BigDecimal amount;

    @ApiModelProperty(value = "是否购买：1-是，0-价签")
    private Integer isPurchased;
}
