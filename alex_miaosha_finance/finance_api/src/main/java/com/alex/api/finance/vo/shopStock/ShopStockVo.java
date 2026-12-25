package com.alex.api.finance.vo.shopStock;

import com.alex.common.common.BaseVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * description:  商店库存表Vo
 * author:       alex
 * createDate:   2024-03-12 16:49:20
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "ShopStockVo", description = "商店库存表Vo")
public class ShopStockVo extends BaseVo<ShopStockVo>{

    @Schema(description = "商品名称")
    private String shopName;

    @Schema(description = "商品编码")
    private String shopCode;

    @Schema(description = "成本价")
    private BigDecimal costAmount;

    @Schema(description = "零售价")
    private BigDecimal saleAmount;

    @Schema(description = "状态,字典(is_valid) 1：有效,0:失效)")
    private String isValid;

    @Schema(description = "进货日期")
    private LocalDateTime saleDate;

    @Schema(description = "类别,字典(shop_category)")
    private String category;

    @Schema(description = "进货地点,字典(stock_place) ")
    private String purchasePlace;

    @Schema(description = "数量")
    private BigDecimal saleNum;

    @Schema(description = "原商品编码")
    private String oldShopCode;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "是否商品页面")
    private Boolean isShopping;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "款式")
    private String style;

    @Schema(description = "颜色")
    private String color;

    @Schema(description = "尺码")
    private String size;

    @Schema(description = "库存批次")
    private String stockBatch;
}
