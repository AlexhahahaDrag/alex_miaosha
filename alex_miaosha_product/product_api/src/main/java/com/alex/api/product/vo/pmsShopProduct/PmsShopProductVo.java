package com.alex.api.product.vo.pmsShopProduct;

import com.alex.common.common.BaseVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * description:  商品网上商品信息Vo
 * author:       alex
 * createDate:   2023-05-15 14:11:10
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "PmsShopProductVo", description = "商品网上商品信息Vo")
public class PmsShopProductVo extends BaseVo<PmsShopProductVo>{

    @Schema(description = "图片url")
    private String image;

    @Schema(description = "价格")
    private BigDecimal price;

    @Schema(description = "name")
    private String name;

    @Schema(description = "商铺")
    private String shop;

    @Schema(description = "标签")
    private String icons;

    @Schema(description = "产品连接")
    private String productUrl;

    @Schema(description = "来源")
    private String source;

    @Schema(description = "查询关键字")
    private String searchKey;

    @Schema(description = "比较价格")
    private BigDecimal comparePrice;

    @Schema(description = "是否是比较")
    private Boolean isCompare;

    @Schema(description = "商品id")
    private String skuId;
}
