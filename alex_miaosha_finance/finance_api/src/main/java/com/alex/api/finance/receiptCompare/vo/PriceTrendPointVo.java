package com.alex.api.finance.receiptCompare.vo;

import com.alex.common.config.Long2StringSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@ApiModel(value = "PriceTrendPointVo", description = "商品历史价格走势点")
public class PriceTrendPointVo {

    @ApiModelProperty(value = "购买/标价时间")
    private LocalDateTime purchaseTime;

    @ApiModelProperty(value = "超市名")
    private String marketName;

    @ApiModelProperty(value = "单价")
    private BigDecimal unitPrice;

    @ApiModelProperty(value = "是否购买：1-是，0-价签（价签在走势图中空心标记）")
    private Integer isPurchased;

    @JsonSerialize(using = Long2StringSerializer.class)
    @ApiModelProperty(value = "小票ID")
    private Long receiptId;
}
