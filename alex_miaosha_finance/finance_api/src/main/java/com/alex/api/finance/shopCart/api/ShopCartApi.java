package com.alex.api.finance.shopCart.api;

import com.alex.base.common.Result;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;
import com.alex.api.finance.shopCart.vo.ShopCartVo;

/**
 * description:  购物车表controller
 * author:       alex
 * createDate:   2024-04-03 11:36:19
 * version:      1.0.0
 */
@Component
@RequestMapping("${api.version:/api/v1}/shop-cart")
// @FeignClient(name = "alex-oss-${spring.profiles.active:dev}", configuration = FeignConfig.class)
public interface ShopCartApi {
    @Operation(summary = "获取购物车表分页", description = "获取购物车表分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "shopCartVo")}
    )
    Result<Page<ShopCartVo>> getShopCartPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                            @RequestParam(value = "pageSize", required = false) Long pageSize,
                                            @RequestBody(required = false) ShopCartVo shopCartVo);
    @Operation(summary = "获取购物车表详情", description = "获取购物车表详情")
    @GetMapping
    Result<ShopCartVo> queryShopCart(@RequestParam(value = "id") String id);
    @Operation(summary = "新增购物车表", description = "新增购物车表")
    @PostMapping
    Result<Boolean> addShopCart(@RequestBody ShopCartVo shopCartVo);
    @Operation(summary = "修改购物车表", description = "修改购物车表")
    @PutMapping
    Result<Boolean> updateShopCart(@RequestBody ShopCartVo shopCartVo);
    @Operation(summary = "刪除购物车表", description = "刪除购物车表")
    @DeleteMapping
    Result<Boolean> deleteShopCart(@RequestParam("ids") String ids);
}
