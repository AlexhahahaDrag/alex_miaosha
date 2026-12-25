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
@Schema(name = "shopFinanceAnalysisVo", description = "商店财务分析Vo")
public class ShopFinanceAnalysisVo {

    @Schema(description = "机构id")
    private Long orgId;

    @Schema(description = "支付方式")
    private String payWay;

    @Schema(description = "支付方式")
    private String payWayName;

    @Schema(description = "商品名称")
    private String shopName;

    @Schema(description = "业务日期")
    private String infoDate;

    @Schema(description = "销售总数")
    private BigDecimal saleAmount;

    @Schema(description = "销售数量")
    private BigDecimal saleNum;

    @Schema(description = "销售成本")
    private BigDecimal saleCost;
}

