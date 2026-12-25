package com.alex.finance.shopOrderDetail.controller;

import com.alex.api.finance.shopOrderDetail.vo.ShopOrderDetailVo;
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
import com.alex.finance.shopOrderDetail.service.ShopOrderDetailService;
import org.springframework.web.bind.annotation.RestController;

/**
 * description:  商店订单明细表restApi
 * author:       alex
 * createDate:   2024-04-09 15:35:21
 * version:      1.0.0
 */
@Tag(name = "商店订单明细表相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/shop-order-detail")
public class ShopOrderDetailController {

    private final ShopOrderDetailService shopOrderDetailService;
    @Operation(summary = "获取商店订单明细表分页", description = "获取商店订单明细表分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "shopOrderDetailVo")}
    )
    public Result<Page<ShopOrderDetailVo>> getPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                             @RequestParam(value = "pageSize", required = false) Long pageSize,
                                             @RequestBody(required = false) ShopOrderDetailVo shopOrderDetailVo) {
        return Result.success(shopOrderDetailService.getPage(pageNum, pageSize, shopOrderDetailVo));
    }
    @Operation(summary = "获取商店订单明细表详情", description = "获取商店订单明细表详情")
    @GetMapping
    public Result<ShopOrderDetailVo> query(@RequestParam(value = "id") Long id) {
        return Result.success(shopOrderDetailService.queryShopOrderDetail(id));
    }

    @AvoidRepeatableCommit
    @Operation(summary = "新增商店订单明细表", description = "新增商店订单明细表")
    @PostMapping
    public Result<Boolean> add(@Validated({Insert.class}) @RequestBody ShopOrderDetailVo shopOrderDetailVo) {
        return Result.success(shopOrderDetailService.addShopOrderDetail(shopOrderDetailVo));
    }
    @Operation(summary = "修改商店订单明细表", description = "修改商店订单明细表")
    @PutMapping
    public Result<Boolean> update(@Validated({Update.class}) @RequestBody ShopOrderDetailVo shopOrderDetailVo) {
        return Result.success(shopOrderDetailService.updateShopOrderDetail(shopOrderDetailVo));
    }
    @Operation(summary = "刪除商店订单明细表", description = "刪除商店订单明细表")
    @DeleteMapping
    public Result<Boolean> delete(@RequestParam("ids") String ids) {
        return Result.success(shopOrderDetailService.deleteShopOrderDetail(ids));
    }
}
