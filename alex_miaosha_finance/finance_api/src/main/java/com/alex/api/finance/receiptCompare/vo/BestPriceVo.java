package com.alex.api.finance.receiptCompare.vo;

import com.alex.common.config.Long2StringSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@ApiModel(value = "BestPriceVo", description = "商品各超市最近价与最低价")
public class BestPriceVo {

    @JsonSerialize(using = Long2StringSerializer.class)
    @ApiModelProperty(value = "标准商品ID")
    private Long productId;

    @ApiModelProperty(value = "超市名")
    private String marketName;

    @ApiModelProperty(value = "最低单价")
    private BigDecimal minPrice;

    @ApiModelProperty(value = "最近单价")
    private BigDecimal latestPrice;

    @ApiModelProperty(value = "最近记录时间")
    private LocalDateTime latestTime;
}
