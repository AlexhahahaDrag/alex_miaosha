package com.alex.api.product.vo.pmsCategory;

import com.alex.common.common.BaseVo;
import com.alex.common.config.Long2StringSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * description:  商品三级分类Vo
 * author:       alex
 * createDate:   2023-03-17 10:06:58
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "PmsCategoryVo", description = "商品三级分类Vo")
public class PmsCategoryVo extends BaseVo<PmsCategoryVo>{

    @Schema(description = "分类id")
    @JsonSerialize(using = Long2StringSerializer.class)
    private Long catId;

    @Schema(description = "分类名称")
    private String name;

    @Schema(description = "父分类id")
    private Long parentCid;

    @Schema(description = "层级")
    private Integer catLevel;

    @Schema(description = "是否显示[0-不显示，1显示]")
    private Integer showStatus;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "图标地址")
    private String icon;

    @Schema(description = "计量单位")
    private String productUnit;

    @Schema(description = "商品数量")
    private Integer productCount;

}
