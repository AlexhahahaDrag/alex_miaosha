package com.alex.finance.shopStockBatch.controller;

import com.alex.api.finance.shopStockBatch.vo.ShopStockBatchVo;
import com.alex.base.common.Result;
import com.alex.common.annotations.AvoidRepeatableCommit;
import com.alex.common.validator.group.Insert;
import com.alex.common.validator.group.Update;
import com.alex.finance.shopStockBatch.service.ShopStockBatchService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * description:  商店库存批次表restApi
 * author:       alex
 * createDate:   2024-05-10 17:30:40
 * version:      1.0.0
 */
@Tag(name = "商店库存批次表相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/shop-stock-batch")
public class ShopStockBatchController {

    private final ShopStockBatchService shopStockBatchService;
    @Operation(summary = "获取商店库存批次表分页", description = "获取商店库存批次表分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "shopStockBatchVo")}
    )
    public Result<Page<ShopStockBatchVo>> getPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                                  @RequestParam(value = "pageSize", required = false) Long pageSize,
                                                  @RequestBody(required = false) ShopStockBatchVo shopStockBatchVo) {
        return Result.success(shopStockBatchService.getPage(pageNum, pageSize, shopStockBatchVo));
    }
    @Operation(summary = "获取商店库存批次表详情", description = "获取商店库存批次表详情")
    @GetMapping
    public Result<ShopStockBatchVo> query(@RequestParam(value = "id") Long id) {
        return Result.success(shopStockBatchService.queryShopStockBatch(id));
    }

    @AvoidRepeatableCommit
    @Operation(summary = "新增商店库存批次表", description = "新增商店库存批次表")
    @PostMapping
    public Result<Boolean> add(@Validated({Insert.class}) @RequestBody ShopStockBatchVo shopStockBatchVo) {
        return Result.success(shopStockBatchService.addShopStockBatch(shopStockBatchVo));
    }
    @Operation(summary = "修改商店库存批次表", description = "修改商店库存批次表")
    @PutMapping
    public Result<Boolean> update(@Validated({Update.class}) @RequestBody ShopStockBatchVo shopStockBatchVo) {
        return Result.success(shopStockBatchService.updateShopStockBatch(shopStockBatchVo));
    }
    @Operation(summary = "刪除商店库存批次表", description = "刪除商店库存批次表")
    @DeleteMapping
    public Result<Boolean> delete(@RequestParam("ids") String ids) {
        return Result.success(shopStockBatchService.deleteShopStockBatch(ids));
    }
    @Operation(summary = "获取商店库存批次表列表", description = "获取商店库存批次表列表")
    @PostMapping(value = "/getList")
    @Parameters({
            @Parameter(description = "查询条件", name = "shopStockBatchVo")}
    )
    public Result<List<ShopStockBatchVo>> getList(@RequestBody(required = false) ShopStockBatchVo shopStockBatchVo) {
        return Result.success(shopStockBatchService.getList(shopStockBatchVo));
    }
}
