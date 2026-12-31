package com.alex.api.finance.receiptCompare.query;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
@ApiModel(value = "MarketCardReq", description = "超市购物卡创建/充值/余额校正请求")
public class MarketCardReq {

    @ApiModelProperty(value = "超市名")
    private String marketName;

    @ApiModelProperty(value = "别名，逗号分隔")
    private String aliases;

    @ApiModelProperty(value = "是否有储值卡：1-是，0-现金超市")
    private Integer hasCard;

    @ApiModelProperty(value = "初始余额 / 充值金额 / 校正后目标余额")
    private BigDecimal amount;

    @ApiModelProperty(value = "备注")
    private String remark;
}
