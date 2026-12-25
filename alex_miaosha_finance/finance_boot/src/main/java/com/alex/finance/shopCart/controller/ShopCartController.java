package com.alex.finance.shopCart.controller;

import com.alex.api.finance.shopCart.vo.ShopCartVo;
import com.alex.base.common.Result;
import com.alex.common.annotations.AvoidRepeatableCommit;
import com.alex.common.validator.group.Insert;
import com.alex.common.validator.group.Update;
import com.alex.finance.shopCart.service.ShopCartService;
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
 * description:  购物车表restApi
 * author:       alex
 * createDate:   2024-04-03 11:36:19
 * version:      1.0.0
 */
@Tag(name = "购物车表相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/shop-cart")
public class ShopCartController {

    private final ShopCartService shopCartService;
    @Operation(summary = "获取购物车表分页", description = "获取购物车表分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "shopCartVo")}
    )
    public Result<Page<ShopCartVo>> getPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                            @RequestParam(value = "pageSize", required = false) Long pageSize,
                                            @RequestBody(required = false) ShopCartVo shopCartVo) {
        return Result.success(shopCartService.getPage(pageNum, pageSize, shopCartVo));
    }
    @Operation(summary = "获取购物车表详情", description = "获取购物车表详情")
    @GetMapping
    public Result<ShopCartVo> query(@RequestParam(value = "id") Long id) {
        return Result.success(shopCartService.queryShopCart(id));
    }

    @AvoidRepeatableCommit
    @Operation(summary = "新增购物车表", description = "新增购物车表")
    @PostMapping
    public Result<Boolean> add(@Validated({Insert.class}) @RequestBody ShopCartVo shopCartVo) {
        return Result.success(shopCartService.addShopCart(shopCartVo));
    }
    @Operation(summary = "修改购物车表", description = "修改购物车表")
    @PutMapping
    public Result<Boolean> update(@Validated({Update.class}) @RequestBody ShopCartVo shopCartVo) {
        return Result.success(shopCartService.updateShopCart(shopCartVo));
    }
    @Operation(summary = "刪除购物车表", description = "刪除购物车表")
    @DeleteMapping
    public Result<Boolean> delete(@RequestParam("ids") String ids) {
        return Result.success(shopCartService.deleteShopCart(ids));
    }
    @Operation(summary = "获取购物车表列表数据", description = "获取购物车表列表数据")
    @PostMapping(value = "/list")
    @Parameters({
            @Parameter(description = "查询条件", name = "shopCartVo")}
    )
    public Result<List<ShopCartVo>> list(@RequestParam(value = "ids", required = false) String ids) {
        return Result.success(shopCartService.list(ids));
    }
}
