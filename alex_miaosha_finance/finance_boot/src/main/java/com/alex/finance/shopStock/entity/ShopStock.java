package com.alex.finance.shopStock.entity;

import com.alex.common.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * description:  商店库存表类
 * author:       alex
 * createDate: 2024-03-12 16:49:20
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("t_shop_stock")
@Schema(name = "ShopStock对象", description = "商店库存表")
public class ShopStock extends BaseEntity<ShopStock>{

    @Schema(description = "商品名称")
    @TableField("shop_name")
    private String shopName;

    @Schema(description = "商品编码")
    @TableField("shop_code")
    private String shopCode;

    @Schema(description = "成本价")
    @TableField("cost_amount")
    private BigDecimal costAmount;

    @Schema(description = "零售价")
    @TableField("sale_amount")
    private BigDecimal saleAmount;

    @Schema(description = "状态,字典(is_valid) 1：有效,0:失效)")
    @TableField("is_valid")
    private String isValid;

    @Schema(description = "进货日期")
    @TableField("sale_date")
    private LocalDateTime saleDate;

    @Schema(description = "类别,字典(shop_category)")
    @TableField("category")
    private String category;

    @Schema(description = "进货地点,字典(stock_place) ")
    @TableField("purchase_place")
    private String purchasePlace;

    @Schema(description = "数量")
    @TableField("sale_num")
    private BigDecimal saleNum;

    @Schema(description = "原商品编码")
    @TableField("old_shop_code")
    private String oldShopCode;

    @Schema(description = "描述")
    @TableField("description")
    private String description;

    @Schema(description = "库存批次")
    @TableField("stock_batch")
    private String stockBatch;
}

