package com.alex.product.controller.pmsSkuInfo;

import com.alex.api.product.vo.pmsSkuInfo.PmsSkuInfoVo;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;
import com.alex.common.annotations.AvoidRepeatableCommit;
import com.alex.common.annotations.LogRestRequest;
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
import com.alex.product.service.pmsSkuInfo.PmsSkuInfoService;
import org.springframework.web.bind.annotation.RestController;

/**
 * description:  sku信息restApi
 * author:       alex
 * createDate:   2023-03-17 10:30:27
 * version:      1.0.0
 */
@Tag(name = "sku信息相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/pms-sku-info")
public class PmsSkuInfoController {

    private final PmsSkuInfoService pmsSkuInfoService;

    @LogRestRequest(apiName = "获取sku信息分页")
    @Operation(summary = "获取sku信息分页", description = "获取sku信息分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "pmsSkuInfoVo")}
    )
    public Result<Page<PmsSkuInfoVo>> getPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                                 @RequestParam(value = "pageSize", required = false) Long pageSize,
                                                 @RequestBody(required = false) PmsSkuInfoVo pmsSkuInfoVo) {
        return Result.success(pmsSkuInfoService.getPage(pageNum, pageSize, pmsSkuInfoVo));
    }

    @LogRestRequest(apiName = "获取sku信息详情")
    @Operation(summary = "获取sku信息详情", description = "获取sku信息详情")
    @GetMapping
    public Result<PmsSkuInfoVo> query(@RequestParam(value = "id") String id) {
        return Result.success(pmsSkuInfoService.queryPmsSkuInfo(id));
    }

    @LogRestRequest(apiName = "新增sku信息")
    @AvoidRepeatableCommit
    @Operation(summary = "新增sku信息", description = "新增sku信息")
    @PostMapping
    public Result<Boolean> add(@Validated({Insert.class}) @RequestBody PmsSkuInfoVo pmsSkuInfoVo) {
        return Result.success(pmsSkuInfoService.addPmsSkuInfo(pmsSkuInfoVo));
    }

    @LogRestRequest(apiName = "修改sku信息")
    @Operation(summary = "修改sku信息", description = "修改sku信息")
    @PutMapping
    public Result<Boolean> update(@Validated({Update.class}) @RequestBody PmsSkuInfoVo pmsSkuInfoVo) {
        return Result.success(pmsSkuInfoService.updatePmsSkuInfo(pmsSkuInfoVo));
    }

    @LogRestRequest(apiName = "刪除sku信息")
    @Operation(summary = "刪除sku信息", description = "刪除sku信息")
    @DeleteMapping
    public Result<Boolean> delete(@RequestParam("ids") String ids) {
        return Result.success(pmsSkuInfoService.deletePmsSkuInfo(ids));
    }
}
