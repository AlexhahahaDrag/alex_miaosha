package com.alex.api.finance.receiptCompare.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 小票/价签识别输出 JSON 契约（第 6 节定版）。
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel(value = "ReceiptOcrVo", description = "小票识别原始JSON契约")
public class ReceiptOcrVo {

    @ApiModelProperty(value = "超市名或null")
    private String marketName;

    @ApiModelProperty(value = "yyyy-MM-dd HH:mm:ss或null")
    private String purchaseTime;

    @ApiModelProperty(value = "折前总额")
    private BigDecimal totalAmount;

    @ApiModelProperty(value = "整单优惠")
    private BigDecimal orderDiscount;

    @ApiModelProperty(value = "实付")
    private BigDecimal payAmount;

    @ApiModelProperty(value = "CARD|CASH|OTHER|null")
    private String payWay;

    @ApiModelProperty(value = "商品明细")
    private List<ReceiptOcrItemVo> items;
}
