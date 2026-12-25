package com.alex.product.entity.pmsSkuInfo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * description:  sku信息类
 * author:       alex
 * createDate: 2023-03-17 10:30:26
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("pms_sku_info")
@Schema(name = "PmsSkuInfo对象", description = "sku信息")
public class PmsSkuInfo {

    @Schema(description = "skuId")
    @TableId(value = "sku_id", type = IdType.ASSIGN_ID)
    private Long skuId;

    @Schema(description = "spuId")
    @TableField("spu_id")
    private Long spuId;

    @Schema(description = "sku名称")
    @TableField("sku_name")
    private String skuName;

    @Schema(description = "sku介绍描述")
    @TableField("sku_desc")
    private String skuDesc;

    @Schema(description = "所属分类id")
    @TableField("catalog_id")
    private Long catalogId;

    @Schema(description = "品牌id")
    @TableField("brand_id")
    private Long brandId;

    @Schema(description = "默认图片")
    @TableField("sku_default_img")
    private String skuDefaultImg;

    @Schema(description = "标题")
    @TableField("sku_title")
    private String skuTitle;

    @Schema(description = "副标题")
    @TableField("sku_subtitle")
    private String skuSubtitle;

    @Schema(description = "价格")
    @TableField("price")
    private BigDecimal price;

    @Schema(description = "销量")
    @TableField("sale_count")
    private Long saleCount;

}
