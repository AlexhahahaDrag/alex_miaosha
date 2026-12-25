package com.alex.product.controller.pmsCategory;

import com.alex.api.product.vo.pmsCategory.PmsCategoryVo;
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
import com.alex.product.service.pmsCategory.PmsCategoryService;
import org.springframework.web.bind.annotation.RestController;

/**
 * description:  商品三级分类restApi
 * author:       alex
 * createDate:   2023-03-17 10:06:58
 * version:      1.0.0
 */
@Tag(name = "商品三级分类相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/pms-category")
public class PmsCategoryController {

    private final PmsCategoryService pmsCategoryService;

    @LogRestRequest(apiName = "获取商品三级分类分页")
    @Operation(summary = "获取商品三级分类分页", description = "获取商品三级分类分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "pmsCategoryVo")}
    )
    public Result<Page<PmsCategoryVo>> getPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                                 @RequestParam(value = "pageSize", required = false) Long pageSize,
                                                 @RequestBody(required = false) PmsCategoryVo pmsCategoryVo) {
        return Result.success(pmsCategoryService.getPage(pageNum, pageSize, pmsCategoryVo));
    }

    @LogRestRequest(apiName = "获取商品三级分类详情")
    @Operation(summary = "获取商品三级分类详情", description = "获取商品三级分类详情")
    @GetMapping
    public Result<PmsCategoryVo> query(@RequestParam(value = "id") String id) {
        return Result.success(pmsCategoryService.queryPmsCategory(id));
    }

    @LogRestRequest(apiName = "新增商品三级分类")
    @AvoidRepeatableCommit
    @Operation(summary = "新增商品三级分类", description = "新增商品三级分类")
    @PostMapping
    public Result<Boolean> add(@Validated({Insert.class}) @RequestBody PmsCategoryVo pmsCategoryVo) {
        return Result.success(pmsCategoryService.addPmsCategory(pmsCategoryVo));
    }

    @LogRestRequest(apiName = "修改商品三级分类")
    @Operation(summary = "修改商品三级分类", description = "修改商品三级分类")
    @PutMapping
    public Result<Boolean> update(@Validated({Update.class}) @RequestBody PmsCategoryVo pmsCategoryVo) {
        return Result.success(pmsCategoryService.updatePmsCategory(pmsCategoryVo));
    }

    @LogRestRequest(apiName = "刪除商品三级分类")
    @Operation(summary = "刪除商品三级分类", description = "刪除商品三级分类")
    @DeleteMapping
    public Result<Boolean> delete(@RequestParam("ids") String ids) {
        return Result.success(pmsCategoryService.deletePmsCategory(ids));
    }
}
