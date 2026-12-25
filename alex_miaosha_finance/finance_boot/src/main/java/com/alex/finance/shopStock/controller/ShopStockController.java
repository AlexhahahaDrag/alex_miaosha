package com.alex.finance.shopStock.controller;

import com.alex.api.finance.vo.shopStock.ShopStockVo;
import com.alex.base.common.Result;
import com.alex.common.annotations.AvoidRepeatableCommit;
import com.alex.common.validator.group.Insert;
import com.alex.common.validator.group.Update;
import com.alex.finance.shopStock.service.ShopStockService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * description:  商店库存表restApi
 * author:       alex
 * createDate:   2024-03-12 16:49:20
 * version:      1.0.0
 */
@Tag(name = "商店库存表相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/shop-stock")
public class ShopStockController {

    private final ShopStockService shopStockService;
    @Operation(summary = "获取商店库存表分页", description = "获取商店库存表分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "shopStockVo")}
    )
    public Result<Page<ShopStockVo>> getPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                             @RequestParam(value = "pageSize", required = false) Long pageSize,
                                             @RequestBody(required = false) ShopStockVo shopStockVo) {
        return Result.success(shopStockService.getPage(pageNum, pageSize, shopStockVo));
    }
    @Operation(summary = "获取商店库存表详情", description = "获取商店库存表详情")
    @GetMapping
    public Result<ShopStockVo> query(@RequestParam(value = "id") Long id) {
        return Result.success(shopStockService.queryShopStock(id));
    }

    @AvoidRepeatableCommit
    @Operation(summary = "新增商店库存表", description = "新增商店库存表")
    @PostMapping
    public Result<Boolean> add(@Validated({Insert.class}) @RequestBody ShopStockVo shopStockVo) {
        return Result.success(shopStockService.addShopStock(shopStockVo));
    }
    @Operation(summary = "修改商店库存表", description = "修改商店库存表")
    @PutMapping
    public Result<Boolean> update(@Validated({Update.class}) @RequestBody ShopStockVo shopStockVo) {
        return Result.success(shopStockService.updateShopStock(shopStockVo));
    }
    @Operation(summary = "刪除商店库存表", description = "刪除商店库存表")
    @DeleteMapping
    public Result<Boolean> delete(@RequestParam("ids") String ids) {
        return Result.success(shopStockService.deleteShopStock(ids));
    }
    @Operation(summary = "根据商品ids获取商品列表", description = "根据商品ids获取商品列表")
    @GetMapping(path = "/getShopList")
    public Result<List<ShopStockVo>> getShopList(@RequestParam(value = "ids") String ids)  {
        return Result.success(shopStockService.getShopList(ids));
    }
    @PostMapping(value = "/importShopStockInfo")
    @Operation(summary = "导入商品库存信息", description = "导入商品库存信息")
    public Result<Boolean> importShopStockInfo(@RequestPart("file") MultipartFile file) {
        return Result.success(shopStockService.importShopStockInfo(file));
    }
}

