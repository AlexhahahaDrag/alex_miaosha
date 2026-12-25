package com.alex.api.finance.shopStockBatch.vo;

import com.alex.common.common.BaseVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * description:  商店库存批次表Vo
 * author:       alex
 * createDate:   2024-05-10 17:30:40
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "ShopStockBatchVo", description = "商店库存批次表Vo")
public class ShopStockBatchVo extends BaseVo<ShopStockBatchVo>{

    @Schema(description = "订单编码")
    private String batchCode;

    @Schema(description = "订单名称")
    private String batchName;

    @Schema(description = "状态,字典(is_valid) 1：有效,0:失效)")
    private String isValid;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "进货地点,字典(stock_place) ")
    private String purchasePlace;

    @Schema(description = "进货地点,字典(stock_place) ")
    private String purchasePlaceName;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "成本")
    private Double cost;

    @Schema(description = "差旅费")
    private Double travelExpense;

    @Schema(description = "进货日期")
    private LocalDateTime purchaseDate;
}
