package com.alex.finance.shopStockAttrs.controller;

import com.alex.api.finance.shopStockAttrs.vo.ShopStockAttrsVo;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;
import com.alex.common.annotations.AvoidRepeatableCommit;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.alex.common.validator.group.Insert;
import com.alex.common.validator.group.Update;
import org.springframework.validation.annotation.Validated;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import com.alex.base.common.Result;
import org.springframework.web.bind.annotation.RequestMapping;
import com.alex.finance.shopStockAttrs.service.ShopStockAttrsService;
import org.springframework.web.bind.annotation.RestController;

/**
 * description:  商店库存属性表restApi
 * author:       alex
 * createDate:   2024-04-16 19:50:29
 * version:      1.0.0
 */
@Tag(name = "商店库存属性表相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/shop-stock-attrs")
public class ShopStockAttrsController {

    private final ShopStockAttrsService shopStockAttrsService;
    @Operation(summary = "获取商店库存属性表分页", description = "获取商店库存属性表分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "shopStockAttrsVo")}
    )
    public Result<Page<ShopStockAttrsVo>> getPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                             @RequestParam(value = "pageSize", required = false) Long pageSize,
                                             @RequestBody(required = false) ShopStockAttrsVo shopStockAttrsVo) {
        return Result.success(shopStockAttrsService.getPage(pageNum, pageSize, shopStockAttrsVo));
    }
    @Operation(summary = "获取商店库存属性表详情", description = "获取商店库存属性表详情")
    @GetMapping
    public Result<ShopStockAttrsVo> query(@RequestParam(value = "id") Long id) {
        return Result.success(shopStockAttrsService.queryShopStockAttrs(id));
    }

    @AvoidRepeatableCommit
    @Operation(summary = "新增商店库存属性表", description = "新增商店库存属性表")
    @PostMapping
    public Result<Boolean> add(@Validated({Insert.class}) @RequestBody ShopStockAttrsVo shopStockAttrsVo) {
        return Result.success(shopStockAttrsService.addShopStockAttrs(shopStockAttrsVo));
    }
    @Operation(summary = "修改商店库存属性表", description = "修改商店库存属性表")
    @PutMapping
    public Result<Boolean> update(@Validated({Update.class}) @RequestBody ShopStockAttrsVo shopStockAttrsVo) {
        return Result.success(shopStockAttrsService.updateShopStockAttrs(shopStockAttrsVo));
    }
    @Operation(summary = "刪除商店库存属性表", description = "刪除商店库存属性表")
    @DeleteMapping
    public Result<Boolean> delete(@RequestParam("ids") String ids) {
        return Result.success(shopStockAttrsService.deleteShopStockAttrs(ids));
    }
}
