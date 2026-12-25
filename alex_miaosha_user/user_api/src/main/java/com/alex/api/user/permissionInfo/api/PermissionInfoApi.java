package com.alex.api.user.permissionInfo.api;

import com.alex.api.user.permissionInfo.fallback.PermissionInfoFallbackFactory;
import com.alex.api.user.permissionInfo.vo.PermissionInfoVo;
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
 * description:  权限信息表controller
 * author:       majf
 * createDate:   2024-01-16 15:43:56
 * version:      1.0.0
 */
@Component
@FeignClient(contextId = "permissionInfoApi", name = "alex-user-${spring.profiles.active:dev}", path = "${api.version:/api/v1}/permission-info", configuration = FeignConfig.class, fallbackFactory = PermissionInfoFallbackFactory.class)
public interface PermissionInfoApi {
    @Operation(summary = "获取权限信息表分页", description = "获取权限信息表分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "permissionInfoVo")}
    )
    Result<Page<PermissionInfoVo>> getPermissionInfoPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                            @RequestParam(value = "pageSize", required = false) Long pageSize,
                                            @RequestBody(required = false) PermissionInfoVo permissionInfoVo);
    @Operation(summary = "获取权限信息表详情", description = "获取权限信息表详情")
    @GetMapping
    Result<PermissionInfoVo> queryPermissionInfo(@RequestParam(value = "id") String id);
    @Operation(summary = "新增权限信息表", description = "新增权限信息表")
    @PostMapping
    Result<Boolean> addPermissionInfo(@RequestBody PermissionInfoVo permissionInfoVo);
    @Operation(summary = "修改权限信息表", description = "修改权限信息表")
    @PutMapping
    Result<Boolean> updatePermissionInfo(@RequestBody PermissionInfoVo permissionInfoVo);
    @Operation(summary = "刪除权限信息表", description = "刪除权限信息表")
    @DeleteMapping
    Result<Boolean> deletePermissionInfo(@RequestParam("ids") String ids);
}