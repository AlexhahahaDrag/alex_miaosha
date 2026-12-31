package com.alex.api.finance.receiptCompare.query;

import com.alex.common.config.Long2StringSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 小票纠错/绑定/补扣请求；未传字段表示不修改，传 null 的字段保持原值。
 */
@Data
@ApiModel(value = "ReceiptUpdateReq", description = "小票纠错请求")
public class ReceiptUpdateReq {

    @JsonSerialize(using = Long2StringSerializer.class)
    @ApiModelProperty(value = "绑定超市卡ID")
    private Long marketCardId;

    @ApiModelProperty(value = "PAPER/ELEC/TAKEOUT/PRICE_TAG")
    private String receiptType;

    @ApiModelProperty(value = "购买时间")
    private LocalDateTime purchaseTime;

    @ApiModelProperty(value = "折前总额；不传则由后端按 Σitems.amount 重算")
    private BigDecimal totalAmount;

    @ApiModelProperty(value = "整单优惠")
    private BigDecimal orderDiscount;

    @ApiModelProperty(value = "实付")
    private BigDecimal payAmount;

    @ApiModelProperty(value = "CARD/CASH/OTHER")
    private String payWay;

    @ApiModelProperty(value = "MANUAL 表示人工确认支付方式")
    private String payWaySource;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "明细纠错列表（传入则整体替换未删除明细）")
    private List<ReceiptItemUpdateReq> items;
}
