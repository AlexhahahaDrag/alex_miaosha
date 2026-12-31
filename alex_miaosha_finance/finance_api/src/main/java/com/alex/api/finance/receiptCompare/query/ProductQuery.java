package com.alex.api.finance.receiptCompare.query;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "ProductQuery", description = "标准商品查询条件")
public class ProductQuery {

    @ApiModelProperty(value = "品牌/商品名/规格关键字")
    private String keyword;

    @ApiModelProperty(value = "品牌")
    private String brand;

    @ApiModelProperty(value = "分类")
    private String category;
}
