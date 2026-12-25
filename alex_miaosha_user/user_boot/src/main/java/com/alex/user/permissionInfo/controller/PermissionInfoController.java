package com.alex.user.permissionInfo.controller;

import com.alex.api.user.permissionInfo.vo.PermissionInfoVo;
import com.alex.base.common.Result;
import com.alex.common.annotations.AvoidRepeatableCommit;
import com.alex.common.annotations.LogRestRequest;
import com.alex.common.validator.group.Insert;
import com.alex.common.validator.group.Update;
import com.alex.user.permissionInfo.service.PermissionInfoService;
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
 * description:  权限信息表restApi
 * author:       majf
 * createDate:   2024-01-16 15:43:56
 * version:      1.0.0
 */
@Tag(name = "权限信息表相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/permission-info")
public class PermissionInfoController {

    private final PermissionInfoService permissionInfoService;

    @LogRestRequest(apiName = "获取权限信息表分页")
    @Operation(summary = "获取权限信息表分页", description = "获取权限信息表分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "permissionInfoVo")}
    )
    public Result<Page<PermissionInfoVo>> getPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                                @RequestParam(value = "pageSize", required = false) Long pageSize,
                                                @RequestBody(required = false) PermissionInfoVo permissionInfoVo) {
        return Result.success(permissionInfoService.getPage(pageNum, pageSize, permissionInfoVo));
    }

    @LogRestRequest(apiName = "获取权限信息表详情")
    @Operation(summary = "获取权限信息表详情", description = "获取权限信息表详情")
    @GetMapping
    public Result<PermissionInfoVo> query(@RequestParam(value = "id") Long id) {
        return Result.success(permissionInfoService.queryPermissionInfo(id));
    }

    @LogRestRequest(apiName = "新增权限信息表")
    @AvoidRepeatableCommit
    @Operation(summary = "新增权限信息表", description = "新增权限信息表")
    @PostMapping
    public Result<PermissionInfoVo> add(@Validated({Insert.class}) @RequestBody PermissionInfoVo permissionInfoVo) {
        return Result.success(permissionInfoService.addPermissionInfo(permissionInfoVo));
    }

    @LogRestRequest(apiName = "修改权限信息表")
    @Operation(summary = "修改权限信息表", description = "修改权限信息表")
    @PutMapping
    public Result<PermissionInfoVo> update(@Validated({Update.class}) @RequestBody PermissionInfoVo permissionInfoVo) {
        return Result.success(permissionInfoService.updatePermissionInfo(permissionInfoVo));
    }

    @LogRestRequest(apiName = "删除权限信息表")
    @Operation(summary = "删除权限信息表", description = "删除权限信息表")
    @DeleteMapping
    public Result<Boolean> delete(@RequestParam("ids") String ids) {
        return Result.success(permissionInfoService.deletePermissionInfo(ids));
    }

    @LogRestRequest(apiName = "获取权限管理列表")
    @Operation(summary = "获取权限管理列表", description = "获取权限管理列表")
    @PostMapping(value = "/list")
    public Result<List<PermissionInfoVo>> getList(@RequestBody(required = false) PermissionInfoVo permissionInfoVo) {
        return Result.success(permissionInfoService.getList(permissionInfoVo));
    }
}
