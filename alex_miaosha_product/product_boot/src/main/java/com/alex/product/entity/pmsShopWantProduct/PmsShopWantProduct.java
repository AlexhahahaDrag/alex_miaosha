package com.alex.product.entity.pmsShopWantProduct;

import com.alex.common.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * description:  商品想买网上商品信息类
 * author:       alex
 * createDate: 2023-05-25 16:18:10
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("pms_shop_want_product")
@Schema(name = "PmsShopWantProduct对象", description = "商品想买网上商品信息")
public class PmsShopWantProduct extends BaseEntity<PmsShopWantProduct>{

    @Schema(description = "商品名称")
    @TableField("`name`")
    private String name;

    @Schema(description = "商铺")
    @TableField("shop")
    private String shop;

    @Schema(description = "标签")
    @TableField("icons")
    private String icons;

    @Schema(description = "来源")
    @TableField("`source`")
    private String source;

    @Schema(description = "状态")
    @TableField("status")
    private Integer status;
}
