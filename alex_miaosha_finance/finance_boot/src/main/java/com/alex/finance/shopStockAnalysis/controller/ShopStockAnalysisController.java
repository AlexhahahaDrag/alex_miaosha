package com.alex.finance.shopStockAnalysis.controller;

import com.alex.api.finance.shopStockAnalysis.vo.ShopStockAmountVo;
import com.alex.api.finance.shopStockAnalysis.vo.ShopStockAnalysisVo;
import com.alex.base.common.Result;
import com.alex.finance.shopStockAnalysis.service.ShopStockAnalysisService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * author: majf
 * createDate: 2024/3/2 22:17
 * description: 商店财务分析业务控制
 * version: 1.0.0
 */
@Tag(name = "商店库存分析相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/shop-stock-analysis")
public class ShopStockAnalysisController {

    private final ShopStockAnalysisService shopStockAnalysisService;
    @Operation(summary = "获取店铺库存信息", description = "获取店铺库存信息")
    @GetMapping(value = "/getAllStockInfo")
    public Result<ShopStockAnalysisVo> getAllShopStockInfo() {
        return Result.success(shopStockAnalysisService.getAllShopStockInfo());
    }
    @Operation(summary = "获取店铺金额信息", description = "获取店铺金额信息")
    @GetMapping(value = "/getAllAmountInfo")
    public Result<List<ShopStockAmountVo>> getAllAmountInfo() {
        return Result.success(shopStockAnalysisService.getAllAmountInfo());
    }
    @Operation(summary = "获取现金库存信息", description = "获取现金库存信息")
    @GetMapping(value = "/getCashAmountInfo")
    public Result<ShopStockAmountVo> getCashAmountInfo() {
        return Result.success(shopStockAnalysisService.getCashAmountInfo());
    }
}
