package com.alex.finance.shopOrderDetail.entity;

import com.alex.common.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * description:  商店订单明细表类
 * author:       alex
 * createDate: 2024-04-09 15:35:21
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("t_shop_order_detail")
@Schema(name = "ShopOrderDetail对象", description = "商店订单明细表")
public class ShopOrderDetail extends BaseEntity<ShopOrderDetail>{

    @Schema(description = "订单id")
    @TableField("order_id")
    private Long orderId;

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

    @Schema(description = "支付方式")
    @TableField("pay_way")
    private String payWay;

    @Schema(description = "个数")
    @TableField("sale_num")
    private BigDecimal saleNum;

    @Schema(description = "商品库存id")
    @TableField("shop_stock_id")
    private Long shopStockId;

}
