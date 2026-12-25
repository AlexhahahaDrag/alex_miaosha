package com.alex.api.finance.vo.finance;

import com.alex.common.config.Long2StringSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * description: 月度零花钱预算与消费状态Vo
 * author: alex
 * createDate: 2026-10-08
 * version: 1.0.0
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Schema(name = "FinanceBudgetStatusVo", description = "月度零花钱预算与消费状态Vo")
public class FinanceBudgetStatusVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @JsonSerialize(using = Long2StringSerializer.class)
    @Schema(description = "预算记录ID")
    private Long id;

    @JsonSerialize(using = Long2StringSerializer.class)
    @Schema(description = "家庭组/机构ID")
    private Long orgId;

    @JsonSerialize(using = Long2StringSerializer.class)
    @Schema(description = "归属用户ID(可选)")
    private Long belongTo;

    @Schema(description = "预算月份 (格式: YYYY-MM)")
    private String budgetMonth;

    public String getYearMonth() {
        return this.budgetMonth;
    }

    public void setYearMonth(String yearMonth) {
        this.budgetMonth = yearMonth;
    }

    @Schema(description = "月度零花钱预算金额")
    private BigDecimal budgetAmount;

    @Schema(description = "收支类型(expense:支出, income:收入)")
    private String incomeAndExpenses;

    @Schema(description = "纳入统计的类别编码列表")
    private List<String> categoryCodes;

    @Schema(description = "纳入统计的类别名称列表")
    private List<String> categoryNames;

    @Schema(description = "当月在指定分类下的实际支出总额")
    private BigDecimal actualExpense;

    @Schema(description = "剩余零花钱 (预算 - 实际支出)")
    private BigDecimal remainingAmount;

    @Schema(description = "预算使用百分比 (0~100+)")
    private BigDecimal usagePercent;

    @Schema(description = "是否已超支")
    private Boolean isOverBudget;

    @Schema(description = "当前配置是否继承自历史月")
    private Boolean isInherited;
}
