package com.alex.api.finance.vo.financeAnalysis;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.List;

/**
 * description: 余额分析VO
 * author: alex
 * createDate: 2026/03/29
 * version: 1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "BalanceVo", description = "余额分析VO")
public class BalanceVo {

    @Schema(name = "list", description = "余额明细列表")
    private List<AnalysisVo> list;

    @Schema(name = "momTrend", description = "总金额环比")
    private String momTrend;

    @Schema(name = "yoyTrend", description = "总金额同比")
    private String yoyTrend;

    @Schema(name = "monthIncomeSum", description = "月总收入")
    private BigDecimal monthIncomeSum;

    @Schema(name = "monthExpenseSum", description = "月总支出")
    private BigDecimal monthExpenseSum;

    @Schema(name = "incomeMomTrend", description = "收入环比")
    private String incomeMomTrend;

    @Schema(name = "incomeYoyTrend", description = "收入同比")
    private String incomeYoyTrend;

    @Schema(name = "expenseMomTrend", description = "支出环比")
    private String expenseMomTrend;

    @Schema(name = "expenseYoyTrend", description = "支出同比")
    private String expenseYoyTrend;
}
