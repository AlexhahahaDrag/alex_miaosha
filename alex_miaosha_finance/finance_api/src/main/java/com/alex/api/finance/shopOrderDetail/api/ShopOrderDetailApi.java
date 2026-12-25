package com.alex.api.finance.shopOrderDetail.api;

import com.alex.api.finance.shopOrderDetail.vo.ShopOrderDetailVo;
import com.alex.base.common.Result;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

/**
 * description:  商店订单明细表controller
 * author:       alex
 * createDate:   2024-04-09 15:35:21
 * version:      1.0.0
 */
@Component
@RequestMapping("${api.version:/api/v1}/shop-order-detail")
// @FeignClient(name = "alex-oss-${spring.profiles.active:dev}", configuration = FeignConfig.class)
public interface ShopOrderDetailApi {
    @Operation(summary = "获取商店订单明细表分页", description = "获取商店订单明细表分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "shopOrderDetailVo")}
    )
    Result<Page<ShopOrderDetailVo>> getShopOrderDetailPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                            @RequestParam(value = "pageSize", required = false) Long pageSize,
                                            @RequestBody(required = false) ShopOrderDetailVo shopOrderDetailVo);
    @Operation(summary = "获取商店订单明细表详情", description = "获取商店订单明细表详情")
    @GetMapping
    Result<ShopOrderDetailVo> queryShopOrderDetail(@RequestParam(value = "id") String id);
    @Operation(summary = "新增商店订单明细表", description = "新增商店订单明细表")
    @PostMapping
    Result<Boolean> addShopOrderDetail(@RequestBody ShopOrderDetailVo shopOrderDetailVo);
    @Operation(summary = "修改商店订单明细表", description = "修改商店订单明细表")
    @PutMapping
    Result<Boolean> updateShopOrderDetail(@RequestBody ShopOrderDetailVo shopOrderDetailVo);
    @Operation(summary = "刪除商店订单明细表", description = "刪除商店订单明细表")
    @DeleteMapping
    Result<Boolean> deleteShopOrderDetail(@RequestParam("ids") String ids);
}
