package com.alex.api.finance.vo.financeAnalysis;

import com.alex.common.config.Long2StringSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * description:
 * author: alex
 * createDate: 2022/10/22 15:03
 * version: 1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "AnalysisVo", description = "分析vo")
public class AnalysisVo {

    @Schema(name = "typeCode", description = "类别编码")
    private String typeCode;

    @Schema(name = "typeName", description = "类别")
    private String typeName;

    @Schema(name = "incomeAndExpenses", description = "支出收入类型")
    private String incomeAndExpenses;

    @Schema(name = "amount", description = "钱数")
    private BigDecimal amount;

    @Schema(name = "incomeAmount", description = "收入金额")
    private BigDecimal incomeAmount;

    @Schema(name = "expenseAmount", description = "支出金额")
    private BigDecimal expenseAmount;

    @Schema(name = "infoDate", description = "业务日期")
    private String infoDate;

    @Schema(name = "userId", description = "用户id")
    @JsonSerialize(using = Long2StringSerializer.class)
    private Long userId;

    @Schema(name = "username", description = "用户名")
    private String username;

    @Schema(name = "yoyTrend", description = "同比")
    private String yoyTrend;

    @Schema(name = "momTrend", description = "环比")
    private String momTrend;
}
