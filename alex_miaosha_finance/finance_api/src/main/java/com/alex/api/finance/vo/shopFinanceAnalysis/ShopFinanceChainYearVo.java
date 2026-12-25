package com.alex.api.finance.vo.shopFinanceAnalysis;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * description:  商店财务表Vo
 * author:       majf
 * createDate:   2024-02-23 21:19:49
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "ShopFinanceChainYearVo", description = "商店财务同环比Vo")
public class ShopFinanceChainYearVo {

    @Schema(description = "业务日期")
    private String infoDate;

    @Schema(description = "销售总数")
    private BigDecimal saleAmount;

    @Schema(description = "销售数量")
    private BigDecimal saleNum;

    @Schema(description = "上月销售总数")
    private BigDecimal monthSaleAmount;

    @Schema(description = "上月销售数量")
    private BigDecimal monthSaleNum;

    @Schema(description = "去年同期销售总数")
    private BigDecimal yearSaleAmount;

    @Schema(description = "去年同期销售数量")
    private BigDecimal yearSaleNum;

    @Schema(description = "销售额环比")
    private BigDecimal saleAmountChain;

    @Schema(description = "销售数量环比")
    private BigDecimal saleNumChain;

    @Schema(description = "销售额同比")
    private BigDecimal saleAmountYear;

    @Schema(description = "销售数量同比")
    private BigDecimal saleNumYear;
}

