package com.alex.product.controller.pmsAttr;

import com.alex.api.product.vo.pmsAttr.PmsAttrVo;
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
import com.alex.product.service.pmsAttr.PmsAttrService;
import org.springframework.web.bind.annotation.RestController;

/**
 * description:  商品属性restApi
 * author:       alex
 * createDate:   2023-12-28 19:50:53
 * version:      1.0.0
 */
@Tag(name = "商品属性相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/pms-attr")
public class PmsAttrController {

    private final PmsAttrService pmsAttrService;

    @LogRestRequest(apiName = "获取商品属性分页")
    @Operation(summary = "获取商品属性分页", description = "获取商品属性分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "pmsAttrVo")}
    )
    public Result<Page<PmsAttrVo>> getPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                                 @RequestParam(value = "pageSize", required = false) Long pageSize,
                                                 @RequestBody(required = false) PmsAttrVo pmsAttrVo) {
        return Result.success(pmsAttrService.getPage(pageNum, pageSize, pmsAttrVo));
    }

    @LogRestRequest(apiName = "获取商品属性详情")
    @Operation(summary = "获取商品属性详情", description = "获取商品属性详情")
    @GetMapping
    public Result<PmsAttrVo> query(@RequestParam(value = "id") String id) {
        return Result.success(pmsAttrService.queryPmsAttr(id));
    }

    @LogRestRequest(apiName = "新增商品属性")
    @AvoidRepeatableCommit
    @Operation(summary = "新增商品属性", description = "新增商品属性")
    @PostMapping
    public Result<Boolean> add(@Validated({Insert.class}) @RequestBody PmsAttrVo pmsAttrVo) {
        return Result.success(pmsAttrService.addPmsAttr(pmsAttrVo));
    }

    @LogRestRequest(apiName = "修改商品属性")
    @Operation(summary = "修改商品属性", description = "修改商品属性")
    @PutMapping
    public Result<Boolean> update(@Validated({Update.class}) @RequestBody PmsAttrVo pmsAttrVo) {
        return Result.success(pmsAttrService.updatePmsAttr(pmsAttrVo));
    }

    @LogRestRequest(apiName = "刪除商品属性")
    @Operation(summary = "刪除商品属性", description = "刪除商品属性")
    @DeleteMapping
    public Result<Boolean> delete(@RequestParam("ids") String ids) {
        return Result.success(pmsAttrService.deletePmsAttr(ids));
    }
}
