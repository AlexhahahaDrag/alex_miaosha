package com.alex.product.controller.pmsBrand;

import com.alex.api.product.vo.pmsBrand.PmsBrandVo;
import com.alex.base.common.Result;
import com.alex.common.validator.group.Insert;
import com.alex.common.validator.group.Update;
import com.alex.product.service.pmsBrand.PmsBrandService;
import com.alex.common.annotations.AvoidRepeatableCommit;
import com.alex.common.annotations.LogRestRequest;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * description:  品牌restApi
 * author:       alex
 * createDate:   2023-03-05 21:39:54
 * version:      1.0.0
 */
@Tag(name = "品牌相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/pms-brand")
public class PmsBrandController {

    private final PmsBrandService pmsBrandService;

    @LogRestRequest(apiName = "获取品牌分页")
    @Operation(summary = "获取品牌分页", description = "获取品牌分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "pmsBrandVo")}
    )
    public Result<Page<PmsBrandVo>> getPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                                 @RequestParam(value = "pageSize", required = false) Long pageSize,
                                                 @RequestBody(required = false) PmsBrandVo pmsBrandVo) {
        return Result.success(pmsBrandService.getPage(pageNum, pageSize, pmsBrandVo));
    }

    @LogRestRequest(apiName = "获取品牌详情")
    @Operation(summary = "获取品牌详情", description = "获取品牌详情")
    @GetMapping
    public Result<PmsBrandVo> query(@RequestParam(value = "id") String id) {
        return Result.success(pmsBrandService.queryPmsBrand(id));
    }

    @LogRestRequest(apiName = "新增品牌")
    @AvoidRepeatableCommit
    @Operation(summary = "新增品牌", description = "新增品牌")
    @PostMapping
    public Result<Boolean> add(@Validated({Insert.class}) @RequestBody PmsBrandVo pmsBrandVo) {
        return Result.success(pmsBrandService.addPmsBrand(pmsBrandVo));
    }

    @LogRestRequest(apiName = "修改品牌")
    @Operation(summary = "修改品牌", description = "修改品牌")
    @PutMapping
    public Result<Boolean> update(@Validated({Update.class}) @RequestBody PmsBrandVo pmsBrandVo) {
        return Result.success(pmsBrandService.updatePmsBrand(pmsBrandVo));
    }

    @LogRestRequest(apiName = "刪除品牌")
    @Operation(summary = "刪除品牌", description = "刪除品牌")
    @DeleteMapping
    public Result<Boolean> delete(@RequestParam("ids") String ids) {
        return Result.success(pmsBrandService.deletePmsBrand(ids));
    }

    @LogRestRequest(apiName = "测试接口")
    @Operation(summary = "test", description = "刪除品牌")
    @GetMapping(value = "test")
    public Result<String> test() {
        return Result.success(pmsBrandService.test());
    }
}
