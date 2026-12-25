package com.alex.finance.shopFinance.entity;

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
 * description:  商店财务表类
 * author:       majf
 * createDate: 2024-02-23 21:19:49
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("t_shop_finance")
@Schema(name = "ShopFinance对象", description = "商店财务表")
public class ShopFinance extends BaseEntity<ShopFinance>{

    @Schema(description = "商品名称")
    @TableField("shop_name")
    private String shopName;

    @Schema(description = "商品编码")
    @TableField("shop_code")
    private String shopCode;

    @Schema(description = "售价")
    @TableField("sale_amount")
    private BigDecimal saleAmount;

    @Schema(description = "是否有效")
    @TableField("is_valid")
    private String isValid;

    @Schema(description = "销售日期")
    @TableField("sale_date")
    private LocalDateTime saleDate;

    @Schema(description = "收支类型")
    @TableField("income_and_expenses")
    private String incomeAndExpenses;

    @Schema(description = "支付方式")
    @TableField("pay_way")
    private String payWay;

    @Schema(description = "个数")
    @TableField("sale_num")
    private BigDecimal saleNum;

    @Schema(description = "销售订单id")
    @TableField("shop_order_id")
    private Long shopOrderId;

    @Schema(description = "商品库存id")
    @TableField("shop_stock_id")
    private Long shopStockId;
}

