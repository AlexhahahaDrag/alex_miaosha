package com.alex.finance.shopFinanceAnalysis.controller;

import com.alex.api.finance.vo.shopFinanceAnalysis.ShopFinanceAnalysisVo;
import com.alex.api.finance.vo.shopFinanceAnalysis.ShopFinanceChainYearVo;
import com.alex.base.common.Result;
import com.alex.finance.shopFinanceAnalysis.service.ShopFinanceAnalysisService;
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
 * author: majf
 * createDate: 2024/3/2 22:17
 * description: 商店财务分析业务控制
 * version: 1.0.0
 */
@Tag(name = "商店财务分析相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/shop-finance-analysis")
public class ShopFinanceAnalysisController {

    private final ShopFinanceAnalysisService shopFinanceAnalysisService;
    @Operation(summary = "获取天收入明细", description = "获取天收入明细")
    @GetMapping(value = "/getDayShopFinanceInfo")
    @Parameters({
            @Parameter(description = "时间(yyyy-mm)", name = "searchDate", required = true)}
    )
    public Result<List<ShopFinanceAnalysisVo>> getDayShopFinanceInfo(@RequestParam(value = "searchDate") String searchDate) {
        return Result.success(shopFinanceAnalysisService.getDayShopFinanceInfo(searchDate));
    }
    @Operation(summary = "获取月收入明细", description = "获取月收入明细")
    @GetMapping(value = "/getMonthShopFinanceInfo")
    @Parameters({
            @Parameter(description = "时间(yyyy-mm)", name = "searchDate", required = true)}
    )
    public Result<List<ShopFinanceAnalysisVo>> getMonthShopFinanceInfo(@RequestParam(value = "searchDate") String searchDate) {
        return Result.success(shopFinanceAnalysisService.getMonthShopFinanceInfo(searchDate));
    }
    @Operation(summary = "获取支付方式分布", description = "获取支付方式分布")
    @GetMapping(value = "/getPayWayInfo")
    @Parameters({
            @Parameter(description = "时间(yyyy-mm)", name = "searchDate", required = true)}
    )
    public Result<List<ShopFinanceAnalysisVo>> getPayWayInfo(@RequestParam(value = "searchDate") String searchDate) {
        return Result.success(shopFinanceAnalysisService.getPayWayInfo(searchDate));
    }
    @Operation(summary = "获取商品名称分布", description = "获取商品名称分布")
    @GetMapping(value = "/getShopNameInfo")
    @Parameters({
            @Parameter(description = "时间(yyyy-mm)", name = "searchDate", required = true)}
    )
    public Result<List<ShopFinanceAnalysisVo>> getShopNameInfo(@RequestParam(value = "searchDate") String searchDate) {
        return Result.success(shopFinanceAnalysisService.getShopNameInfo(searchDate));
    }
    @Operation(summary = "获取商品销售环同比", description = "获取商品销售环同比")
    @GetMapping(value = "/getChainAndYear")
    @Parameters({
            @Parameter(description = "时间(yyyy-mm)", name = "startDate", required = true),
            @Parameter(description = "时间(yyyy-mm)", name = "endDate", required = true)}
    )
    public Result<ShopFinanceChainYearVo> getChainAndYear(@RequestParam(value = "startDate") String startDate,
                                                          @RequestParam(value = "endDate") String endDate) {
        return Result.success(shopFinanceAnalysisService.getChainAndYear(startDate, endDate));
    }
    @Operation(summary = "获取当前利润信息", description = "获取当前利润信息")
    @GetMapping(value = "/getBenefitInfo")
    @Parameters({
            @Parameter(description = "时间(yyyy-mm)", name = "startDate", required = true),
            @Parameter(description = "时间(yyyy-mm)", name = "endDate", required = true),
            @Parameter(description = "查找类型(year/month)", name = "searchType", required = true)}
    )
    public Result<ShopFinanceChainYearVo> getBenefitInfo(@RequestParam(value = "startDate") String startDate,
                                                         @RequestParam(value = "endDate") String endDate,
                                                         @RequestParam(value = "searchType") String searchType) {
        return Result.success(shopFinanceAnalysisService.getBenefitInfo(startDate, endDate, searchType));
    }
}

