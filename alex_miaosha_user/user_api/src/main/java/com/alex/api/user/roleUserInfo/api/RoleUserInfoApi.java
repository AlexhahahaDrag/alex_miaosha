package com.alex.api.user.roleUserInfo.api;

import com.alex.api.user.roleUserInfo.fallback.RoleUserInfoFallbackFactory;
import com.alex.api.user.roleUserInfo.vo.RoleUserInfoVo;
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
 * description:  用户角色信息表controller
 * author:       majf
 * createDate:   2024-01-15 15:12:07
 * version:      1.0.0
 */
@Component
@FeignClient(contextId = "roleUserInfoApi", name = "alex-user-${spring.profiles.active:dev}", path = "${api.version:/api/v1}/role-user-info", configuration = FeignConfig.class, fallbackFactory = RoleUserInfoFallbackFactory.class)
public interface RoleUserInfoApi {
    @Operation(summary = "获取用户角色信息表分页", description = "获取用户角色信息表分页")
    @PostMapping(value = "page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "roleUserInfoVo")}
    )
    Result<Page<RoleUserInfoVo>> getRoleUserInfoPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                                     @RequestParam(value = "pageSize", required = false) Long pageSize,
                                                     @RequestBody(required = false) RoleUserInfoVo roleUserInfoVo);
    @Operation(summary = "获取用户角色信息表详情", description = "获取用户角色信息表详情")
    @GetMapping
    Result<RoleUserInfoVo> queryRoleUserInfo(@RequestParam(value = "id") String id);
    @Operation(summary = "新增用户角色信息表", description = "新增用户角色信息表")
    @PostMapping
    Result<Boolean> addRoleUserInfo(@RequestBody RoleUserInfoVo roleUserInfoVo);
    @Operation(summary = "修改用户角色信息表", description = "修改用户角色信息表")
    @PutMapping
    Result<Boolean> updateRoleUserInfo(@RequestBody RoleUserInfoVo roleUserInfoVo);
    @Operation(summary = "刪除用户角色信息表", description = "刪除用户角色信息表")
    @DeleteMapping
    Result<Boolean> deleteRoleUserInfo(@RequestParam("ids") String ids);
}
