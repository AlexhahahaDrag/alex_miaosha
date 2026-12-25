package com.alex.finance.dict.controller;

import com.alex.api.finance.vo.dict.DictInfoVo;
import com.alex.base.common.Result;
import com.alex.common.validator.group.Insert;
import com.alex.common.validator.group.Update;
import com.alex.finance.dict.entity.DictInfo;
import com.alex.finance.dict.service.DictInfoService;
import com.alex.common.annotations.AvoidRepeatableCommit;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * description:  字典表restApi
 * author:       alex
 * createDate:   2022-10-13 17:47:15
 * version:      1.0.0
 */
@Tag(name = "字典表相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/dict-info")
public class DictInfoController {

    private final DictInfoService dictInfoService;
    @Operation(summary = "获取字典表分页", description = "获取字典表分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "dictInfoVo")}
    )
    public Result<Page<DictInfoVo>> getPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                            @RequestParam(value = "pageSize", required = false) Long pageSize,
                                            @RequestBody(required = false) DictInfoVo dictInfoVo) {
        return Result.success(dictInfoService.getPage(pageNum, pageSize, dictInfoVo));
    }
    @Operation(summary = "获取字典表详情", description = "获取字典表详情")
    @GetMapping
    public Result<DictInfoVo> query(@RequestParam(value = "id") String id) {
        return Result.success(dictInfoService.queryDictInfo(id));
    }

    @AvoidRepeatableCommit
    @Operation(summary = "新增字典表", description = "新增字典表")
    @PostMapping
    public Result<DictInfo> add(@Validated({Insert.class}) @RequestBody DictInfoVo dictInfoVo) {
        return Result.success(dictInfoService.addDictInfo(dictInfoVo));
    }
    @Operation(summary = "修改字典表", description = "修改字典表")
    @PutMapping
    public Result<DictInfo> update(@Validated({Update.class}) @RequestBody DictInfoVo dictInfoVo) {
        return Result.success(dictInfoService.updateDictInfo(dictInfoVo));
    }
    @Operation(summary = "刪除字典表", description = "刪除字典表")
    @DeleteMapping
    public Result<Boolean> delete(@RequestParam("ids") String ids) {
        return Result.success(dictInfoService.deleteDictInfo(ids));
    }
    @Operation(summary = "获取字典表列表", description = "获取字典表列表")
    @GetMapping(value = "/listByBelong")
    @Parameters({
            @Parameter(description = "分类", name = "belongTo")}
    )
    public Result<List<DictInfoVo>> listByBelong(@RequestParam(value = "belongTo", required = false) String belongTo) {
        return Result.success(dictInfoService.listByBelong(belongTo));
    }
    @Operation(summary = "初始化字典数据", description = "初始化字典数据")
    @GetMapping(value = "/initDict")
    public Result<Boolean> initDictRedis() {
        return Result.success(dictInfoService.initDictRedis());
    }
}
