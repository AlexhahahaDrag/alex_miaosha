package com.alex.product.controller.pmsShopWantProduct;

import com.alex.api.product.vo.pmsShopWantProduct.PmsShopWantProductVo;
import com.alex.base.common.Result;
import com.alex.common.annotations.AvoidRepeatableCommit;
import com.alex.common.annotations.LogRestRequest;
import com.alex.common.validator.group.Insert;
import com.alex.common.validator.group.Update;
import com.alex.product.service.pmsShopWantProduct.PmsShopWantProductService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * description:  商品想买网上商品信息restApi
 * author:       alex
 * createDate:   2023-05-25 16:18:10
 * version:      1.0.0
 */
@Tag(name = "商品想买网上商品信息相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/pms-shop-want-product")
public class PmsShopWantProductController {

    private final PmsShopWantProductService pmsShopWantProductService;

    @LogRestRequest(apiName = "获取商品想买网上商品信息分页")
    @Operation(summary = "获取商品想买网上商品信息分页", description = "获取商品想买网上商品信息分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "pmsShopWantProductVo")}
    )
    public Result<Page<PmsShopWantProductVo>> getPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                                 @RequestParam(value = "pageSize", required = false) Long pageSize,
                                                 @RequestBody(required = false) PmsShopWantProductVo pmsShopWantProductVo) {
        return Result.success(pmsShopWantProductService.getPage(pageNum, pageSize, pmsShopWantProductVo));
    }

    @LogRestRequest(apiName = "获取商品想买网上商品信息详情")
    @Operation(summary = "获取商品想买网上商品信息详情", description = "获取商品想买网上商品信息详情")
    @GetMapping
    public Result<PmsShopWantProductVo> query(@RequestParam(value = "id") String id) {
        return Result.success(pmsShopWantProductService.queryPmsShopWantProduct(id));
    }

    @LogRestRequest(apiName = "新增商品想买网上商品信息")
    @AvoidRepeatableCommit
    @Operation(summary = "新增商品想买网上商品信息", description = "新增商品想买网上商品信息")
    @PostMapping
    public Result<Boolean> add(@Validated({Insert.class}) @RequestBody PmsShopWantProductVo pmsShopWantProductVo) {
        return Result.success(pmsShopWantProductService.addPmsShopWantProduct(pmsShopWantProductVo));
    }

    @LogRestRequest(apiName = "修改商品想买网上商品信息")
    @Operation(summary = "修改商品想买网上商品信息", description = "修改商品想买网上商品信息")
    @PutMapping
    public Result<Boolean> update(@Validated({Update.class}) @RequestBody PmsShopWantProductVo pmsShopWantProductVo) {
        return Result.success(pmsShopWantProductService.updatePmsShopWantProduct(pmsShopWantProductVo));
    }

    @LogRestRequest(apiName = "刪除商品想买网上商品信息")
    @Operation(summary = "刪除商品想买网上商品信息", description = "刪除商品想买网上商品信息")
    @DeleteMapping
    public Result<Boolean> delete(@RequestParam("ids") String ids) {
        return Result.success(pmsShopWantProductService.deletePmsShopWantProduct(ids));
    }
}
