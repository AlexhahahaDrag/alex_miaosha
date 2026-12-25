package com.alex.finance.shopCart.entity;

import com.alex.common.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * description:  购物车表类
 * author:       alex
 * createDate: 2024-04-03 11:36:19
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("t_shop_cart")
@Schema(name = "ShopCart对象", description = "购物车表")
public class ShopCart extends BaseEntity<ShopCart>{

    @Schema(description = "商品id")
    @TableField("shop_id")
    private Long shopId;

    @Schema(description = "人员id")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "客户id")
    @TableField("customer_id")
    private Long customerId;

    @Schema(description = "是否有效")
    @TableField("is_valid")
    private String isValid;

    @Schema(description = "数量")
    @TableField("sale_num")
    private BigDecimal saleNum;

}
