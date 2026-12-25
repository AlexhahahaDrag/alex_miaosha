package com.alex.api.finance.shopStockBatch.api;

import com.alex.base.common.Result;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;
import com.alex.api.finance.shopStockBatch.vo.ShopStockBatchVo;

/**
 * description:  商店库存批次表controller
 * author:       alex
 * createDate:   2024-05-10 17:30:40
 * version:      1.0.0
 */
@Component
@RequestMapping("${api.version:/api/v1}/shop-stock-batch")
// @FeignClient(name = "alex-oss-${spring.profiles.active:dev}", configuration = FeignConfig.class)
public interface ShopStockBatchApi {
    @Operation(summary = "获取商店库存批次表分页", description = "获取商店库存批次表分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "shopStockBatchVo")}
    )
    Result<Page<ShopStockBatchVo>> getShopStockBatchPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                            @RequestParam(value = "pageSize", required = false) Long pageSize,
                                            @RequestBody(required = false) ShopStockBatchVo shopStockBatchVo);
    @Operation(summary = "获取商店库存批次表详情", description = "获取商店库存批次表详情")
    @GetMapping
    Result<ShopStockBatchVo> queryShopStockBatch(@RequestParam(value = "id") String id);
    @Operation(summary = "新增商店库存批次表", description = "新增商店库存批次表")
    @PostMapping
    Result<Boolean> addShopStockBatch(@RequestBody ShopStockBatchVo shopStockBatchVo);
    @Operation(summary = "修改商店库存批次表", description = "修改商店库存批次表")
    @PutMapping
    Result<Boolean> updateShopStockBatch(@RequestBody ShopStockBatchVo shopStockBatchVo);
    @Operation(summary = "刪除商店库存批次表", description = "刪除商店库存批次表")
    @DeleteMapping
    Result<Boolean> deleteShopStockBatch(@RequestParam("ids") String ids);
}
