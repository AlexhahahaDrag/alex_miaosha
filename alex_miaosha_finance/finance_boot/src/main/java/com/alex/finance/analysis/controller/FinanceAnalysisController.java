package com.alex.finance.analysis.controller;

import com.alex.api.finance.vo.financeAnalysis.AnalysisVo;
import com.alex.api.finance.vo.financeAnalysis.BalanceVo;
import com.alex.base.common.Result;
import com.alex.finance.analysis.service.FinanceAnalysisService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * description: 财务分析控制类
 * author: alex
 * createDate: 2022/10/22 14:42
 * version: 1.0.0
 */
@Tag(name = "财务分析相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/finance-analysis")
public class FinanceAnalysisController {

        private final FinanceAnalysisService financeAnalysisService;
        @Operation(summary = "获取余额", description = "获取余额")
        @GetMapping(value = "/getBalance")
        @Parameters({
                        @Parameter(description = "人员", name = "belongTo"),
                        @Parameter(description = "时间(yyyy-mm)", name = "searchDate") })
        public Result<BalanceVo> getBalance(@RequestParam(value = "belongTo", required = false) Long belongTo,
                        @RequestParam(value = "searchDate", required = false) String searchDate) {
                return Result.success(financeAnalysisService.getBalance(belongTo, searchDate));
        }
        @Operation(summary = "获取收入", description = "获取收入")
        @GetMapping(value = "/getIncomeAndExpense")
        @Parameters({
                        @Parameter(description = "人员", name = "belongTo"),
                        @Parameter(description = "时间(yyyy-mm)", name = "searchDate", required = true),
                        @Parameter(description = "收入支出类型（收入:income,支出:expense）", name = "type") })
        public Result<List<AnalysisVo>> getIncomeAndExpense(
                        @RequestParam(value = "belongTo", required = false) Long belongTo,
                        @RequestParam(value = "searchDate") String searchDate,
                        @RequestParam(value = "type", required = false) String type) {
                return Result.success(financeAnalysisService.getIncomeAndExpense(belongTo, searchDate, type));
        }
        @Operation(summary = "获取天花费明细", description = "获取天花费明细")
        @GetMapping(value = "/getDayExpense")
        @Parameters({
                        @Parameter(description = "人员", name = "belongTo"),
                        @Parameter(description = "时间(yyyy-mm)", name = "searchDate", required = true) })
        public Result<List<AnalysisVo>> getDayExpense(@RequestParam(value = "belongTo", required = false) Long belongTo,
                        @RequestParam(value = "searchDate") String searchDate) {
                return Result.success(financeAnalysisService.getDayExpense(belongTo, searchDate));
        }
        @Operation(summary = "获取月花费明细", description = "获取月花费明细")
        @GetMapping(value = "/getMonthExpense")
        @Parameters({
                        @Parameter(description = "人员", name = "belongTo"),
                        @Parameter(description = "时间(yyyy-mm)", name = "searchDate", required = true) })
        public Result<List<AnalysisVo>> getMonthExpense(
                        @RequestParam(value = "belongTo", required = false) Long belongTo,
                        @RequestParam(value = "searchDate") String searchDate) {
                return Result.success(financeAnalysisService.getMonthExpense(belongTo, searchDate));
        }
}
