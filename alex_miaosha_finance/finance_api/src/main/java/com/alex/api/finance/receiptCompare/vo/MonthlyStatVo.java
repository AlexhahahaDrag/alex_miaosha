package com.alex.api.finance.receiptCompare.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
@ApiModel(value = "MonthlyStatVo", description = "月度超市消费汇总")
public class MonthlyStatVo {

    @ApiModelProperty(value = "月份 yyyy-MM")
    private String month;

    @ApiModelProperty(value = "超市名")
    private String marketName;

    @ApiModelProperty(value = "实付合计")
    private BigDecimal totalPayAmount;

    @ApiModelProperty(value = "小票数")
    private Integer receiptCount;
}
