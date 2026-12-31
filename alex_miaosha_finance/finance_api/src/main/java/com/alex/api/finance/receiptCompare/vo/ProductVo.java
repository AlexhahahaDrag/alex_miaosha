package com.alex.api.finance.receiptCompare.vo;

import com.alex.common.common.BaseVo;
import com.alex.common.config.Long2StringSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
@ApiModel(value = "ProductVo", description = "小票比价-ProductVo")
public class ProductVo extends BaseVo<ProductVo> {

    @ApiModelProperty(value = "品牌")
    private String brand;
    @ApiModelProperty(value = "商品名")
    private String name;
    @ApiModelProperty(value = "规格")
    private String spec;
    @ApiModelProperty(value = "分类")
    private String category;
    @ApiModelProperty(value = "单位")
    private String unit;
    @ApiModelProperty(value = "备注")
    private String remark;
}
