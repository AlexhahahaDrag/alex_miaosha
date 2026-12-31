package com.alex.finance.receiptCompare.entity;

import com.alex.common.common.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

@Getter
@Setter
@Accessors(chain = true)
@TableName("receipt_product_alias_info_t")
@ApiModel(value = "ReceiptProductAliasInfo对象", description = "小票比价-商品别名")
public class ReceiptProductAliasInfo extends BaseEntity<ReceiptProductAliasInfo> {

    @ApiModelProperty(value = "组织ID")
    @TableField("org_id")
    private Long orgId;
    @ApiModelProperty(value = "归属用户ID")
    @TableField("user_id")
    private Long userId;
    @ApiModelProperty(value = "小票原文名")
    @TableField("raw_name")
    private String rawName;
    @ApiModelProperty(value = "标准商品ID")
    @TableField("product_id")
    private Long productId;
}
