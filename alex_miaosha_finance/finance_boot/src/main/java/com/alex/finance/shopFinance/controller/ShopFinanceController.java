package com.alex.finance.shopFinance.controller;

import com.alex.api.finance.vo.shopFinance.ShopFinanceVo;
import com.alex.base.common.Result;
import com.alex.common.annotations.AvoidRepeatableCommit;
import com.alex.common.validator.group.Insert;
import com.alex.common.validator.group.Update;
import com.alex.finance.shopFinance.service.ShopFinanceService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * description:  商店财务表restApi
 * author:       majf
 * createDate:   2024-02-23 21:19:49
 * version:      1.0.0
 */
@Tag(name = "商店财务表相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/shop-finance")
public class ShopFinanceController {

    private final ShopFinanceService shopFinanceService;
    @Operation(summary = "获取商店财务表分页", description = "获取商店财务表分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "shopFinanceVo")}
    )
    public Result<Page<ShopFinanceVo>> getPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                                 @RequestParam(value = "pageSize", required = false) Long pageSize,
                                                 @RequestBody(required = false) ShopFinanceVo shopFinanceVo) {
        return Result.success(shopFinanceService.getPage(pageNum, pageSize, shopFinanceVo));
    }
    @Operation(summary = "获取商店财务表详情", description = "获取商店财务表详情")
    @GetMapping
    public Result<ShopFinanceVo> query(@RequestParam(value = "id") Long id) {
        return Result.success(shopFinanceService.queryShopFinance(id));
    }

    @AvoidRepeatableCommit
    @Operation(summary = "新增商店财务表", description = "新增商店财务表")
    @PostMapping
    public Result<Boolean> add(@Validated({Insert.class}) @RequestBody ShopFinanceVo shopFinanceVo) {
        return Result.success(shopFinanceService.addShopFinance(shopFinanceVo));
    }
    @Operation(summary = "修改商店财务表", description = "修改商店财务表")
    @PutMapping
    public Result<Boolean> update(@Validated({Update.class}) @RequestBody ShopFinanceVo shopFinanceVo) {
        return Result.success(shopFinanceService.updateShopFinance(shopFinanceVo));
    }
    @Operation(summary = "刪除商店财务表", description = "刪除商店财务表")
    @DeleteMapping
    public Result<Boolean> delete(@RequestParam("ids") String ids) {
        return Result.success(shopFinanceService.deleteShopFinance(ids));
    }
}

