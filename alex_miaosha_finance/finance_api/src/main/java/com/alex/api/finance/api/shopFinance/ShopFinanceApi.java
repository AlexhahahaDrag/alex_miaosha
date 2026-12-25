package com.alex.api.finance.api.shopFinance;

import com.alex.api.finance.vo.shopFinance.ShopFinanceVo;
import com.alex.base.common.Result;
import com.alex.common.config.FeignConfig;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

/**
 * description:  商店财务表controller
 * author:       majf
 * createDate:   2024-02-23 21:19:49
 * version:      1.0.0
 */
@Component
@RequestMapping("${api.version:/api/v1}/shop-finance")
@FeignClient(name = "alex-oss-${spring.profiles.active:dev}", configuration = FeignConfig.class)
public interface ShopFinanceApi {
    @Operation(summary = "获取商店财务表分页", description = "获取商店财务表分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "shopFinanceVo")}
    )
    Result<Page<ShopFinanceVo>> getShopFinancePage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                                   @RequestParam(value = "pageSize", required = false) Long pageSize,
                                                   @RequestBody(required = false) ShopFinanceVo shopFinanceVo);
    @Operation(summary = "获取商店财务表详情", description = "获取商店财务表详情")
    @GetMapping
    Result<ShopFinanceVo> queryShopFinance(@RequestParam(value = "id") String id);
    @Operation(summary = "新增商店财务表", description = "新增商店财务表")
    @PostMapping
    Result<Boolean> addShopFinance(@RequestBody ShopFinanceVo shopFinanceVo);
    @Operation(summary = "修改商店财务表", description = "修改商店财务表")
    @PutMapping
    Result<Boolean> updateShopFinance(@RequestBody ShopFinanceVo shopFinanceVo);
    @Operation(summary = "刪除商店财务表", description = "刪除商店财务表")
    @DeleteMapping
    Result<Boolean> deleteShopFinance(@RequestParam("ids") String ids);
}
