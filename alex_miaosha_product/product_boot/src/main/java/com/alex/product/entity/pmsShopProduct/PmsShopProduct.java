package com.alex.product.entity.pmsShopProduct;

import com.alex.common.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * description:  商品网上商品信息类
 * author:       alex
 * createDate: 2023-05-15 14:11:10
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("pms_shop_product")
@Schema(name = "PmsShopProduct对象", description = "商品网上商品信息")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PmsShopProduct extends BaseEntity<PmsShopProduct>{

    @Schema(description = "图片url")
    @TableField("image")
    private String image;

    @Schema(description = "价格")
    @TableField("price")
    private BigDecimal price;

    @Schema(description = "name")
    @TableField("`name`")
    private String name;

    @Schema(description = "商铺")
    @TableField("shop")
    private String shop;

    @Schema(description = "标签")
    @TableField("icons")
    private String icons;

    @Schema(description = "产品连接")
    @TableField("product_url")
    private String productUrl;

    @Schema(description = "来源")
    @TableField("`source`")
    private String source;

    @Schema(description = "查询关键字")
    @TableField("search_key")
    private String searchKey;

    @Schema(description = "商品id")
    @TableField("sku_id")
    private String skuId;

    @Schema(description = "是否比较")
    @TableField("is_compare")
    private Boolean isCompare;
}
