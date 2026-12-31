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
@TableName("receipt_product_info_t")
@ApiModel(value = "ReceiptProductInfo对象", description = "小票比价-标准商品（全局共享）")
public class ReceiptProductInfo extends BaseEntity<ReceiptProductInfo> {

    @ApiModelProperty(value = "品牌")
    @TableField("brand")
    private String brand;
    @ApiModelProperty(value = "商品名")
    @TableField("name")
    private String name;
    @ApiModelProperty(value = "规格")
    @TableField("spec")
    private String spec;
    @ApiModelProperty(value = "分类")
    @TableField("category")
    private String category;
    @ApiModelProperty(value = "单位")
    @TableField("unit")
    private String unit;
    @ApiModelProperty(value = "备注")
    @TableField("remark")
    private String remark;
}
