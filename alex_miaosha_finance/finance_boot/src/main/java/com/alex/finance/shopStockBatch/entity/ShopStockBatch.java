package com.alex.finance.shopStockBatch.entity;

import com.alex.common.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * description:  商店库存批次表类
 * author:       alex
 * createDate:   2024-05-10 17:30:40
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("t_shop_stock_batch")
@Schema(name = "ShopStockBatch对象", description = "商店库存批次表")
public class ShopStockBatch extends BaseEntity<ShopStockBatch>{

    @Schema(description = "订单编码")
    @TableField("batch_code")
    private String batchCode;

    @Schema(description = "订单名称")
    @TableField("batch_name")
    private String batchName;

    @Schema(description = "状态,字典(is_valid) 1：有效,0:失效)")
    @TableField("is_valid")
    private String isValid;

    @Schema(description = "描述")
    @TableField("`description`")
    private String description;

    @Schema(description = "进货地点,字典(stock_place) ")
    @TableField("purchase_place")
    private String purchasePlace;

    @Schema(description = "成本")
    @TableField("cost")
    private Double cost;

    @Schema(description = "差旅费")
    @TableField("travel_expense")
    private Double travelExpense;

    @Schema(description = "进货日期")
    @TableField("purchase_date")
    private LocalDateTime purchaseDate;
}
