package com.alex.api.finance.vo.shopFinance;

import com.alex.common.common.BaseVo;
import com.alex.common.config.Long2StringSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * description:  商店财务表Vo
 * author:       majf
 * createDate:   2024-02-23 21:19:49
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "ShopFinanceVo", description = "商店财务表Vo")
public class ShopFinanceVo extends BaseVo<ShopFinanceVo>{

    @Schema(description = "商品名称")
    private String shopName;

    @Schema(description = "商品编码")
    private String shopCode;

    @Schema(description = "收支类型")
    private String incomeAndExpenses;

    @Schema(description = "支付方式")
    private String payWay;

    @Schema(description = "售价")
    private BigDecimal saleAmount;

    @Schema(description = "个数")
    private BigDecimal saleNum;

    @Schema(description = "售价从")
    private BigDecimal saleAmountFrom;

    @Schema(description = "售价到")
    private BigDecimal saleAmountEnd;

    @Schema(description = "是否有效")
    private String isValid;

    @Schema(description = "销售日期")
    private LocalDateTime saleDate;

    @Schema(description = "销售日期从")
    private LocalDate saleDateFrom;

    @Schema(description = "销售日期到")
    private LocalDate saleDateEnd;

    @Schema(description = "销售订单id")
    @JsonSerialize(using = Long2StringSerializer.class)
    private Long shopOrderId;

    @Schema(description = "商品库存id")
    @JsonSerialize(using = Long2StringSerializer.class)
    private Long shopStockId;
}
