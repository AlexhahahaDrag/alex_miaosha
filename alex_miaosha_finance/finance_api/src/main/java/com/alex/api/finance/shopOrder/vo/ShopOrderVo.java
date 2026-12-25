package com.alex.api.finance.shopOrder.vo;

import com.alex.api.finance.shopOrderDetail.vo.ShopOrderDetailVo;
import com.alex.common.common.BaseVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * description:  商店订单表Vo
 * author:       alex
 * createDate:   2024-04-09 15:20:01
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "ShopOrderVo", description = "商店订单表Vo")
public class ShopOrderVo extends BaseVo<ShopOrderVo>{

    @Schema(description = "订单编码")
    private String saleOrderCode;

    @Schema(description = "订单名称")
    private String saleOrderName;

    @Schema(description = "总销售金额")
    private BigDecimal saleAmount;

    @Schema(description = "状态,字典(is_valid) 1：有效,0:失效)")
    private String isValid;

    @Schema(description = "销售日期")
    private LocalDateTime saleDate;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "支付方式")
    private String payWay;

    @Schema(description = "销售数量")
    private BigDecimal saleCount;

    @Schema(description = "商品列表")
    private List<ShopOrderDetailVo> shopOrderDetailVoList;
}
