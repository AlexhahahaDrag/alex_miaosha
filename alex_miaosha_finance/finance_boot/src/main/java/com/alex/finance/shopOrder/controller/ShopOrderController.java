package com.alex.finance.shopOrder.controller;

import com.alex.api.finance.shopOrder.vo.ShopOrderVo;
import com.alex.base.common.Result;
import com.alex.common.annotations.AvoidRepeatableCommit;
import com.alex.common.validator.group.Insert;
import com.alex.common.validator.group.Update;
import com.alex.finance.shopOrder.service.ShopOrderService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * description:  商店订单表restApi
 * author:       alex
 * createDate:   2024-04-09 15:20:01
 * version:      1.0.0
 */
@Tag(name = "商店订单表相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/shop-order")
public class ShopOrderController {

    private final ShopOrderService shopOrderService;
    @Operation(summary = "获取商店订单表分页", description = "获取商店订单表分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "shopOrderVo")}
    )
    public Result<Page<ShopOrderVo>> getPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                             @RequestParam(value = "pageSize", required = false) Long pageSize,
                                             @RequestBody(required = false) ShopOrderVo shopOrderVo) {
        return Result.success(shopOrderService.getPage(pageNum, pageSize, shopOrderVo));
    }
    @Operation(summary = "获取商店订单表详情", description = "获取商店订单表详情")
    @GetMapping
    public Result<ShopOrderVo> query(@RequestParam(value = "id") Long id) {
        return Result.success(shopOrderService.queryShopOrder(id));
    }

    @AvoidRepeatableCommit
    @Operation(summary = "新增商店订单表", description = "新增商店订单表")
    @PostMapping
    public Result<Boolean> add(@Validated({Insert.class}) @RequestBody ShopOrderVo shopOrderVo) {
        return Result.success(shopOrderService.addShopOrder(shopOrderVo));
    }
    @Operation(summary = "修改商店订单表", description = "修改商店订单表")
    @PutMapping
    public Result<Boolean> update(@Validated({Update.class}) @RequestBody ShopOrderVo shopOrderVo) {
        return Result.success(shopOrderService.updateShopOrder(shopOrderVo));
    }
    @Operation(summary = "刪除商店订单表", description = "刪除商店订单表")
    @DeleteMapping
    public Result<Boolean> delete(@RequestParam("ids") String ids) {
        return Result.success(shopOrderService.deleteShopOrder(ids));
    }

    @AvoidRepeatableCommit
    @Operation(summary = "提交订单", description = "提交订单")
    @PostMapping(path = "/submitOrder")
    public Result<Boolean> submitOrder(@RequestBody ShopOrderVo shopOrderVo) {
        return Result.success(shopOrderService.submitOrder(shopOrderVo));
    }
}
