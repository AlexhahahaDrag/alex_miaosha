package com.alex.api.finance.shopOrderDetail.vo;

import com.alex.common.common.BaseVo;
import com.alex.common.config.Long2StringSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * description:  商店订单明细表Vo
 * author:       alex
 * createDate:   2024-04-09 15:35:21
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "ShopOrderDetailVo", description = "商店订单明细表Vo")
public class ShopOrderDetailVo extends BaseVo<ShopOrderDetailVo>{

    @Schema(description = "订单id")
    @JsonSerialize(using = Long2StringSerializer.class)
    private Long orderId;

    @Schema(description = "商品名称")
    private String shopName;

    @Schema(description = "商品编码")
    private String shopCode;

    @Schema(description = "原商品编码")
    private String oldShopCode;


    @Schema(description = "售价")
    private BigDecimal saleAmount;

    @Schema(description = "是否有效")
    private String isValid;

    @Schema(description = "销售日期")
    private LocalDateTime saleDate;

    @Schema(description = "支付方式")
    private String payWay;

    @Schema(description = "个数")
    private BigDecimal saleNum;

    @Schema(description = "商品库存id")
    @JsonSerialize(using = Long2StringSerializer.class)
    private Long shopStockId;

    @Schema(description = "商品购物车id")
    @JsonSerialize(using = Long2StringSerializer.class)
    private Long shopCartId;
}
