package com.alex.api.finance.shopStockAttrs.api;

import com.alex.base.common.Result;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;
import com.alex.api.finance.shopStockAttrs.vo.ShopStockAttrsVo;

/**
 * description:  商店库存属性表controller
 * author:       alex
 * createDate:   2024-04-16 19:50:29
 * version:      1.0.0
 */
@Component
@RequestMapping("${api.version:/api/v1}/shop-stock-attrs")
// @FeignClient(name = "alex-oss-${spring.profiles.active:dev}", configuration = FeignConfig.class)
public interface ShopStockAttrsApi {
    @Operation(summary = "获取商店库存属性表分页", description = "获取商店库存属性表分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "shopStockAttrsVo")}
    )
    Result<Page<ShopStockAttrsVo>> getShopStockAttrsPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                            @RequestParam(value = "pageSize", required = false) Long pageSize,
                                            @RequestBody(required = false) ShopStockAttrsVo shopStockAttrsVo);
    @Operation(summary = "获取商店库存属性表详情", description = "获取商店库存属性表详情")
    @GetMapping
    Result<ShopStockAttrsVo> queryShopStockAttrs(@RequestParam(value = "id") String id);
    @Operation(summary = "新增商店库存属性表", description = "新增商店库存属性表")
    @PostMapping
    Result<Boolean> addShopStockAttrs(@RequestBody ShopStockAttrsVo shopStockAttrsVo);
    @Operation(summary = "修改商店库存属性表", description = "修改商店库存属性表")
    @PutMapping
    Result<Boolean> updateShopStockAttrs(@RequestBody ShopStockAttrsVo shopStockAttrsVo);
    @Operation(summary = "刪除商店库存属性表", description = "刪除商店库存属性表")
    @DeleteMapping
    Result<Boolean> deleteShopStockAttrs(@RequestParam("ids") String ids);
}
