package com.alex.api.user.roleInfo.api;

import com.alex.api.user.roleInfo.fallback.RoleInfoFallbackFactory;
import com.alex.api.user.roleInfo.vo.RoleInfoVo;
import com.alex.api.user.roleInfo.vo.RoleOrgAssignRequest;
import com.alex.api.user.roleInfo.vo.RolePermissionAssignRequest;
import com.alex.api.user.roleInfo.vo.RoleUserAssignRequest;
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
 * description:  角色信息表controller
 * author:       majf
 * createDate:   2024-01-14 21:56:18
 * version:      1.0.0
 */
@Component
@FeignClient(contextId = "roleInfoApi", name = "alex-user-${spring.profiles.active:dev}", path = "${api.version:/api/v1}/role-info", configuration = FeignConfig.class, fallbackFactory = RoleInfoFallbackFactory.class)
public interface RoleInfoApi {
    @Operation(summary = "获取角色信息表分页", description = "获取角色信息表分页")
    @PostMapping(value = "page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "roleInfoVo")}
    )
    Result<Page<RoleInfoVo>> getRoleInfoPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                            @RequestParam(value = "pageSize", required = false) Long pageSize,
                                            @RequestBody(required = false) RoleInfoVo roleInfoVo);
    @Operation(summary = "获取角色信息表详情", description = "获取角色信息表详情")
    @GetMapping
    Result<RoleInfoVo> queryRoleInfo(@RequestParam(value = "id") String id);
    @Operation(summary = "新增角色信息表", description = "新增角色信息表")
    @PostMapping
    Result<String> addRoleInfo(@RequestBody RoleInfoVo roleInfoVo);
    @Operation(summary = "修改角色信息表", description = "修改角色信息表")
    @PutMapping
    Result<Boolean> updateRoleInfo(@RequestBody RoleInfoVo roleInfoVo);
    @Operation(summary = "刪除角色信息表", description = "刪除角色信息表")
    @DeleteMapping
    Result<Boolean> deleteRoleInfo(@RequestParam("ids") String ids);
    @Operation(summary = "角色分配用户", description = "角色管理辅助入口，修改用户角色关系")
    @PostMapping("/assign-users")
    Result<Boolean> assignUsers(@RequestBody RoleUserAssignRequest request);
    @Operation(summary = "角色分配权限", description = "全量替换角色权限关系")
    @PostMapping("/assign-permissions")
    Result<Boolean> assignPermissions(@RequestBody RolePermissionAssignRequest request);
    @Operation(summary = "角色分配机构", description = "全量替换角色机构绑定")
    @PostMapping("/assign-orgs")
    Result<Boolean> assignOrgs(@RequestBody RoleOrgAssignRequest request);
}