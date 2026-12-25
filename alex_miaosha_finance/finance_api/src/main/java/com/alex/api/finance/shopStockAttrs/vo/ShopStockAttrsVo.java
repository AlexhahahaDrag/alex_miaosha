package com.alex.api.finance.shopStockAttrs.vo;

import com.alex.common.common.BaseVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * description:  商店库存属性表Vo
 * author:       alex
 * createDate:   2024-04-16 19:50:29
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "ShopStockAttrsVo", description = "商店库存属性表Vo")
public class ShopStockAttrsVo extends BaseVo<ShopStockAttrsVo>{

    @Schema(description = "库存id")
    private Long stockId;

    @Schema(description = "商品属性编码")
    private String attrCode;

    @Schema(description = "商品属性名称")
    private String attrName;

    @Schema(description = "商品属性值")
    private String attrValue;

    @Schema(description = "状态,字典(is_valid) 1：有效,0:失效)")
    private String isValid;

    @Schema(description = "描述")
    private String description;

}
