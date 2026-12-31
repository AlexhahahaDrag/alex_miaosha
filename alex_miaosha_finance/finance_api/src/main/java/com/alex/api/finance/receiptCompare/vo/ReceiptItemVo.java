package com.alex.api.finance.receiptCompare.vo;

import com.alex.common.common.BaseVo;
import com.alex.common.config.Long2StringSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import java.math.BigDecimal;

@Getter
@Setter
@Accessors(chain = true)
@ApiModel(value = "ReceiptItemVo", description = "小票比价-ReceiptItemVo")
public class ReceiptItemVo extends BaseVo<ReceiptItemVo> {

    @JsonSerialize(using = Long2StringSerializer.class)
    @ApiModelProperty(value = "机构ID")
    private Long orgId;
    @JsonSerialize(using = Long2StringSerializer.class)
    @ApiModelProperty(value = "用户ID")
    private Long userId;
    @JsonSerialize(using = Long2StringSerializer.class)
    @ApiModelProperty(value = "小票ID")
    private Long receiptId;
    @JsonSerialize(using = Long2StringSerializer.class)
    @ApiModelProperty(value = "标准商品ID")
    private Long productId;
    @ApiModelProperty(value = "标准商品名")
    private String productName;
    @ApiModelProperty(value = "小票原文名")
    private String rawName;
    @ApiModelProperty(value = "单价")
    private BigDecimal unitPrice;
    @ApiModelProperty(value = "数量")
    private BigDecimal quantity;
    @ApiModelProperty(value = "逐项折扣金额")
    private BigDecimal discount;
    @ApiModelProperty(value = "折前小计")
    private BigDecimal amount;
    @ApiModelProperty(value = "折后小计")
    private BigDecimal actualAmount;
    @ApiModelProperty(value = "是否购买：1-是，0-价签")
    private Integer isPurchased;
}
