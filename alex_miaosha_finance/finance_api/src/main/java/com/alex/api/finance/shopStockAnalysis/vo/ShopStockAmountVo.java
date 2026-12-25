package com.alex.api.finance.shopStockAnalysis.vo;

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
@Schema(name = "ShopStockAmountVo", description = "商店库存金额Vo")
public class ShopStockAmountVo {

    @Schema(description = "机构id")
    private Long orgId;

    @Schema(description = "编码")
    private String typeCode;

    @Schema(description = "名称")
    private String typeName;

    @Schema(description = "金额")
    private BigDecimal amount;
}

