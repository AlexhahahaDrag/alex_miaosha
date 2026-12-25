package com.alex.api.finance.vo.finance;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * description: 财务信息多维统计聚合Vo
 * author: alex
 * createDate: 2026-09-21
 * version: 1.0.0
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Schema(name = "FinanceSummaryVo", description = "财务信息多维统计聚合Vo")
public class FinanceSummaryVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "筛选集总支出金额")
    private BigDecimal totalExpense;

    @Schema(description = "筛选集总收入金额")
    private BigDecimal totalIncome;

    @Schema(description = "筛选集净结余(总收入 - 总支出)")
    private BigDecimal totalBalance;

    @Schema(description = "匹配账单总笔数")
    private Long totalCount;
}
