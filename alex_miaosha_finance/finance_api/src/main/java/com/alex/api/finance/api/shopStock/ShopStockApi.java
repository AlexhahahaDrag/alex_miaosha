package com.alex.api.finance.api.shopStock;

import com.alex.base.common.Result;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;
import com.alex.api.finance.vo.shopStock.ShopStockVo;

/**
 * description:  商店库存表controller
 * author:       alex
 * createDate:   2024-03-12 16:49:20
 * version:      1.0.0
 */
@Component
@RequestMapping("${api.version:/api/v1}/shop-stock")
// @FeignClient(name = "alex-oss-${spring.profiles.active:dev}", configuration = FeignConfig.class)
public interface ShopStockApi {
    @Operation(summary = "获取商店库存表分页", description = "获取商店库存表分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "shopStockVo")}
    )
    Result<Page<ShopStockVo>> getShopStockPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                            @RequestParam(value = "pageSize", required = false) Long pageSize,
                                            @RequestBody(required = false) ShopStockVo shopStockVo);
    @Operation(summary = "获取商店库存表详情", description = "获取商店库存表详情")
    @GetMapping
    Result<ShopStockVo> queryShopStock(@RequestParam(value = "id") String id);
    @Operation(summary = "新增商店库存表", description = "新增商店库存表")
    @PostMapping
    Result<Boolean> addShopStock(@RequestBody ShopStockVo shopStockVo);
    @Operation(summary = "修改商店库存表", description = "修改商店库存表")
    @PutMapping
    Result<Boolean> updateShopStock(@RequestBody ShopStockVo shopStockVo);
    @Operation(summary = "刪除商店库存表", description = "刪除商店库存表")
    @DeleteMapping
    Result<Boolean> deleteShopStock(@RequestParam("ids") String ids);
}
