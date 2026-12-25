package com.alex.finance.finance.controller;

import com.alex.common.annotations.rate.LimitType;
import com.alex.common.annotations.rate.RateLimiter;
import com.alex.api.finance.vo.finance.FinanceBudgetSaveReq;
import com.alex.api.finance.vo.finance.FinanceBudgetStatusVo;
import com.alex.base.common.Result;
import com.alex.common.annotations.AvoidRepeatableCommit;
import com.alex.finance.finance.service.FinanceBudgetInfoService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * description: 月度零花钱预算与消费统计控制器
 * author: alex
 * createDate: 2026-10-08
 * version: 1.0.0
 */
@Tag(name = "月度零花钱预算相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/finance-budget")
public class FinanceBudgetInfoController {

    private final FinanceBudgetInfoService financeBudgetInfoService;
    private final com.alex.finance.finance.service.FinanceBudgetAiService financeBudgetAiService;
    @Operation(summary = "获取指定月份零花钱预算与消费进度状态", description = "当月未设置时自动继承最近历史月配置")
    @GetMapping("/status")
    @Parameters({
            @Parameter(description = "预算月份(YYYY-MM，如 2026-10，为空默认当月)", name = "budgetMonth"),
            @Parameter(description = "年月(兼容老参数)", name = "yearMonth"),
            @Parameter(description = "家庭组/机构ID(可选，为空自动获取登录用户所在机构)", name = "orgId"),
            @Parameter(description = "归属用户ID(可选，用于过滤指定成员)", name = "belongTo")
    })
    public Result<FinanceBudgetStatusVo> getBudgetStatus(
            @RequestParam(value = "budgetMonth", required = false) String budgetMonth,
            @RequestParam(value = "yearMonth", required = false) String yearMonth,
            @RequestParam(value = "orgId", required = false) Long orgId,
            @RequestParam(value = "belongTo", required = false) Long belongTo) {
        String targetMonth = StringUtils.isNotBlank(budgetMonth) ? budgetMonth : yearMonth;
        return Result.success(financeBudgetInfoService.getMonthlyBudgetStatus(targetMonth, orgId, belongTo));
    }
    @Operation(summary = "获取近两月已有记账分类", description = "获取上月及本月已有记账分类")
    @GetMapping("/categories")
    @Parameters({
            @Parameter(description = "预算月份(YYYY-MM，如 2026-10，为空默认当月)", name = "budgetMonth"),
            @Parameter(description = "年月(兼容老参数)", name = "yearMonth"),
            @Parameter(description = "归属用户ID(可选，为空自动获取登录用户)", name = "belongTo")
    })
    public Result<List<String>> getCategories(
            @RequestParam(value = "budgetMonth", required = false) String budgetMonth,
            @RequestParam(value = "yearMonth", required = false) String yearMonth,
            @RequestParam(value = "belongTo", required = false) Long belongTo) {
        String targetMonth = StringUtils.isNotBlank(budgetMonth) ? budgetMonth : yearMonth;
        return Result.success(financeBudgetInfoService.getRecentCategories(targetMonth, belongTo));
    }
    @Operation(summary = "AI 智能预算测算推荐", description = "结合近3个月历史开支画像智能推荐3档预算额度与重点品类")
    @RateLimiter(limitType = LimitType.USER, count = 5, time = 60, message = "AI预算推荐调用过于频繁，请稍后再试")
    @PostMapping("/ai/recommend")
    public Result<com.alex.api.finance.vo.finance.FinanceBudgetAiRecommendVo> recommendBudget(
            @RequestBody com.alex.api.finance.vo.finance.FinanceBudgetAiRecommendReq req) {
        return Result.success(financeBudgetAiService.recommendBudget(req));
    }
    @Operation(summary = "AI 自然语言一句话预算指令解析", description = "解析口语化指令自动提取金额、范围与分类")
    @RateLimiter(limitType = LimitType.USER, count = 10, time = 60, message = "AI预算指令解析过于频繁，请稍后再试")
    @PostMapping("/ai/parse")
    public Result<com.alex.api.finance.vo.finance.FinanceBudgetAiParseVo> parseBudgetCommand(
            @Validated @RequestBody com.alex.api.finance.vo.finance.FinanceBudgetAiParseReq req) {
        return Result.success(financeBudgetAiService.parseBudgetCommand(req));
    }

    @AvoidRepeatableCommit
    @Operation(summary = "保存或更新月度零花钱预算及分类配置", description = "仅影响当前及后续未显式配置的月份")
    @PostMapping("/save")
    public Result<Boolean> saveMonthlyBudget(@Validated @RequestBody FinanceBudgetSaveReq req) {
        return Result.success(financeBudgetInfoService.saveMonthlyBudget(req));
    }
}
