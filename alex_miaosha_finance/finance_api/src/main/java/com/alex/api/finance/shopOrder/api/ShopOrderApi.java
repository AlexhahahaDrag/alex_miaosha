package com.alex.api.finance.shopOrder.api;

import com.alex.base.common.Result;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;
import com.alex.api.finance.shopOrder.vo.ShopOrderVo;

/**
 * description:  商店订单表controller
 * author:       alex
 * createDate:   2024-04-09 15:20:01
 * version:      1.0.0
 */
@Component
@RequestMapping("${api.version:/api/v1}/shop-order")
// @FeignClient(name = "alex-oss-${spring.profiles.active:dev}", configuration = FeignConfig.class)
public interface ShopOrderApi {
    @Operation(summary = "获取商店订单表分页", description = "获取商店订单表分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "shopOrderVo")}
    )
    Result<Page<ShopOrderVo>> getShopOrderPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                            @RequestParam(value = "pageSize", required = false) Long pageSize,
                                            @RequestBody(required = false) ShopOrderVo shopOrderVo);
    @Operation(summary = "获取商店订单表详情", description = "获取商店订单表详情")
    @GetMapping
    Result<ShopOrderVo> queryShopOrder(@RequestParam(value = "id") String id);
    @Operation(summary = "新增商店订单表", description = "新增商店订单表")
    @PostMapping
    Result<Boolean> addShopOrder(@RequestBody ShopOrderVo shopOrderVo);
    @Operation(summary = "修改商店订单表", description = "修改商店订单表")
    @PutMapping
    Result<Boolean> updateShopOrder(@RequestBody ShopOrderVo shopOrderVo);
    @Operation(summary = "刪除商店订单表", description = "刪除商店订单表")
    @DeleteMapping
    Result<Boolean> deleteShopOrder(@RequestParam("ids") String ids);
}
