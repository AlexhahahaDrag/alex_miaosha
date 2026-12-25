package com.alex.api.product.vo.pmsAttr;

import com.alex.common.common.BaseVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * description:  商品属性Vo
 * author:       alex
 * createDate:   2023-12-28 19:50:53
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "PmsAttrVo", description = "商品属性Vo")
public class PmsAttrVo extends BaseVo<PmsAttrVo>{

    @Schema(description = "属性名")
    private String attrName;

    @Schema(description = "是否需要检索[0-不需要，1-需要]")
    private Integer searchType;

    @Schema(description = "属性图标")
    private String icon;

    @Schema(description = "可选值列表[用逗号分隔]")
    private String valueSelect;

    @Schema(description = "属性类型[0-销售属性，1-基本属性，2-既是销售属性又是基本属性]")
    private Integer attrType;

    @Schema(description = "启用状态[0 - 禁用，1 - 启用]")
    private Long enable;

    @Schema(description = "所属分类")
    private Long catelogId;

    @Schema(description = "快速展示【是否展示在介绍上；0-否 1-是】，在sku中仍然可以调整")
    private Integer showDesc;

}
