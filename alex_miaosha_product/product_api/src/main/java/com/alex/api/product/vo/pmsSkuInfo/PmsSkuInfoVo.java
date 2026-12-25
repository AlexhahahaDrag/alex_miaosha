package com.alex.api.product.vo.pmsSkuInfo;

import com.alex.common.common.BaseVo;
import com.alex.common.config.Long2StringSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * description:  sku信息Vo
 * author:       alex
 * createDate:   2023-03-17 10:30:27
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "PmsSkuInfoVo", description = "sku信息Vo")
public class PmsSkuInfoVo extends BaseVo<PmsSkuInfoVo>{

    @Schema(description = "skuId")
    @JsonSerialize(using = Long2StringSerializer.class)
    private Long skuId;

    @Schema(description = "spuId")
    private Long spuId;

    @Schema(description = "sku名称")
    private String skuName;

    @Schema(description = "sku介绍描述")
    private String skuDesc;

    @Schema(description = "所属分类id")
    private Long catalogId;

    @Schema(description = "品牌id")
    private Long brandId;

    @Schema(description = "默认图片")
    private String skuDefaultImg;

    @Schema(description = "标题")
    private String skuTitle;

    @Schema(description = "副标题")
    private String skuSubtitle;

    @Schema(description = "价格")
    private BigDecimal price;

    @Schema(description = "销量")
    private Long saleCount;

}
