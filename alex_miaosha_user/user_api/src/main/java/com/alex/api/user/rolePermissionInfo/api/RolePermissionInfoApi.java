package com.alex.api.user.rolePermissionInfo.api;

import com.alex.api.user.rolePermissionInfo.fallback.RolePermissionInfoFallbackFactory;
import com.alex.api.user.rolePermissionInfo.vo.RolePermissionInfoVo;
import com.alex.base.common.Result;
import com.alex.common.config.FeignConfig;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

/**
 * description:  角色权限信息表controller
 * author:       majf
 * createDate:   2024-01-19 14:52:21
 * version:      1.0.0
 */
@Component
@FeignClient(contextId = "rolePermissionInfoApi", name = "alex-user-${spring.profiles.active:dev}", path = "${api.version:/api/v1}/role-permission-info", configuration = FeignConfig.class, fallbackFactory = RolePermissionInfoFallbackFactory.class)
public interface RolePermissionInfoApi {
    @Operation(summary = "获取角色权限信息表分页", description = "获取角色权限信息表分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "rolePermissionInfoVo")}
    )
    Result<Page<RolePermissionInfoVo>> getRolePermissionInfoPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                                                 @RequestParam(value = "pageSize", required = false) Long pageSize,
                                                                 @RequestBody(required = false) RolePermissionInfoVo rolePermissionInfoVo);
    @Operation(summary = "获取角色权限信息表详情", description = "获取角色权限信息表详情")
    @GetMapping
    Result<RolePermissionInfoVo> queryRolePermissionInfo(@RequestParam(value = "id") String id);
    @Operation(summary = "新增角色权限信息表", description = "新增角色权限信息表")
    @PostMapping
    Result<Boolean> addRolePermissionInfo(@RequestBody RolePermissionInfoVo rolePermissionInfoVo);
    @Operation(summary = "修改角色权限信息表", description = "修改角色权限信息表")
    @PutMapping
    Result<Boolean> updateRolePermissionInfo(@RequestBody RolePermissionInfoVo rolePermissionInfoVo);
    @Operation(summary = "刪除角色权限信息表", description = "刪除角色权限信息表")
    @DeleteMapping
    Result<Boolean> deleteRolePermissionInfo(@RequestParam("ids") String ids);
}