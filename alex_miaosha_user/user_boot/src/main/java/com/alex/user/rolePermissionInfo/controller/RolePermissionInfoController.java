package com.alex.user.rolePermissionInfo.controller;

import com.alex.api.user.rolePermissionInfo.vo.RolePermissionInfoVo;
import com.alex.base.common.Result;
import com.alex.common.annotations.AvoidRepeatableCommit;
import com.alex.common.annotations.LogRestRequest;
import com.alex.common.validator.group.Insert;
import com.alex.common.validator.group.Update;
import com.alex.user.rolePermissionInfo.service.RolePermissionInfoService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * description:  角色权限信息表restApi
 * author:       majf
 * createDate:   2024-01-19 14:52:21
 * version:      1.0.0
 */
@Tag(name = "角色权限信息表相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/role-permission-info")
public class RolePermissionInfoController {

    private final RolePermissionInfoService rolePermissionInfoService;

    @LogRestRequest(apiName = "获取角色权限信息表分页")
    @Operation(summary = "获取角色权限信息表分页", description = "获取角色权限信息表分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "rolePermissionInfoVo")}
    )
    public Result<Page<RolePermissionInfoVo>> getPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                                      @RequestParam(value = "pageSize", required = false) Long pageSize,
                                                      @RequestBody(required = false) RolePermissionInfoVo rolePermissionInfoVo) {
        return Result.success(rolePermissionInfoService.getPage(pageNum, pageSize, rolePermissionInfoVo));
    }

    @LogRestRequest(apiName = "获取角色权限信息表详情")
    @Operation(summary = "获取角色权限信息表详情", description = "获取角色权限信息表详情")
    @GetMapping
    public Result<RolePermissionInfoVo> query(@RequestParam(value = "id") Long id) {
        return Result.success(rolePermissionInfoService.queryRolePermissionInfo(id));
    }

    @LogRestRequest(apiName = "新增角色权限信息表")
    @AvoidRepeatableCommit
    @Operation(summary = "新增角色权限信息表", description = "新增角色权限信息表")
    @PostMapping
    public Result<Boolean> add(@Validated({Insert.class}) @RequestBody RolePermissionInfoVo rolePermissionInfoVo) {
        return Result.success(rolePermissionInfoService.addRolePermissionInfo(rolePermissionInfoVo));
    }

    @LogRestRequest(apiName = "修改角色权限信息表")
    @Operation(summary = "修改角色权限信息表", description = "修改角色权限信息表")
    @PutMapping
    public Result<Boolean> update(@Validated({Update.class}) @RequestBody RolePermissionInfoVo rolePermissionInfoVo) {
        return Result.success(rolePermissionInfoService.updateRolePermissionInfo(rolePermissionInfoVo));
    }

    @LogRestRequest(apiName = "删除角色权限信息表")
    @Operation(summary = "删除角色权限信息表", description = "删除角色权限信息表")
    @DeleteMapping
    public Result<Boolean> delete(@RequestParam("ids") String ids) {
        return Result.success(rolePermissionInfoService.deleteRolePermissionInfo(ids));
    }
}
