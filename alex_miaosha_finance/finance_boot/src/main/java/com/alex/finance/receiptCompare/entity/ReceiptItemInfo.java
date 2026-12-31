package com.alex.finance.receiptCompare.entity;

import com.alex.common.common.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;

@Getter
@Setter
@Accessors(chain = true)
@TableName("receipt_item_info_t")
@ApiModel(value = "ReceiptItemInfo对象", description = "小票比价-小票明细")
public class ReceiptItemInfo extends BaseEntity<ReceiptItemInfo> {

    @ApiModelProperty(value = "机构ID")
    @TableField("org_id")
    private Long orgId;
    @ApiModelProperty(value = "用户ID")
    @TableField("user_id")
    private Long userId;
    @ApiModelProperty(value = "小票ID")
    @TableField("receipt_id")
    private Long receiptId;
    @ApiModelProperty(value = "标准商品ID")
    @TableField("product_id")
    private Long productId;
    @ApiModelProperty(value = "小票原文名")
    @TableField("raw_name")
    private String rawName;
    @ApiModelProperty(value = "单价")
    @TableField("unit_price")
    private BigDecimal unitPrice;
    @ApiModelProperty(value = "数量")
    @TableField("quantity")
    private BigDecimal quantity;
    @ApiModelProperty(value = "逐项折扣金额")
    @TableField("discount")
    private BigDecimal discount;
    @ApiModelProperty(value = "折前小计")
    @TableField("amount")
    private BigDecimal amount;
    @ApiModelProperty(value = "折后小计")
    @TableField("actual_amount")
    private BigDecimal actualAmount;
    @ApiModelProperty(value = "是否购买：1-是，0-价签")
    @TableField("is_purchased")
    private Integer isPurchased;
}
