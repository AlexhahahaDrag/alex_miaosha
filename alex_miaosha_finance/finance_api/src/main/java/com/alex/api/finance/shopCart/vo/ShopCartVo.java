package com.alex.api.finance.shopCart.vo;

import com.alex.common.common.BaseVo;
import com.alex.common.config.Long2StringSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * description:  购物车表Vo
 * author:       alex
 * createDate:   2024-04-03 11:36:19
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "ShopCartVo", description = "购物车表Vo")
public class ShopCartVo extends BaseVo<ShopCartVo>{

    @Schema(description = "商品id")
    @JsonSerialize(using = Long2StringSerializer.class)
    private Long shopId;

    @Schema(description = "人员id")
    @JsonSerialize(using = Long2StringSerializer.class)
    private Long userId;

    @Schema(description = "客户id")
    @JsonSerialize(using = Long2StringSerializer.class)
    private Long customerId;

    @Schema(description = "是否有效")
    private String isValid;

    @Schema(description = "数量")
    private BigDecimal saleNum;

    @Schema(description = "库存数量")
    private BigDecimal stockNum;

    @Schema(description = "商品名称")
    private String shopName;

    @Schema(description = "商品编码")
    private String shopCode;

    @Schema(description = "零售价")
    private BigDecimal saleAmount;

    @Schema(description = "类别,字典(shop_category)")
    private String category;

    @Schema(description = "进货地点,字典(stock_place) ")
    private String purchasePlace;

    @Schema(description = "原商品编码")
    private String oldShopCode;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "checked")
    private Boolean checked;
}
