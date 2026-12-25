package com.alex.user.roleInfo.controller;

import com.alex.api.user.roleInfo.vo.RoleInfoVo;
import com.alex.api.user.roleInfo.vo.RoleOrgAssignRequest;
import com.alex.api.user.roleInfo.vo.RolePermissionAssignRequest;
import com.alex.api.user.roleInfo.vo.RoleUserAssignRequest;
import com.alex.base.common.Result;
import com.alex.common.annotations.AvoidRepeatableCommit;
import com.alex.common.annotations.LogRestRequest;
import com.alex.common.validator.group.Insert;
import com.alex.common.validator.group.Update;
import com.alex.user.roleInfo.service.RoleInfoService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * description:  角色信息表restApi
 * author:       majf
 * createDate:   2024-01-14 21:56:18
 * version:      1.0.0
 */
@Tag(name = "角色信息表相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/role-info")
public class RoleInfoController {

    private final RoleInfoService roleInfoService;
    private final com.alex.user.roleInfo.service.RoleAiService roleAiService;

    @LogRestRequest(apiName = "获取角色信息表分页")
    @Operation(summary = "获取角色信息表分页", description = "获取角色信息表分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "roleInfoVo")}
    )
    public Result<Page<RoleInfoVo>> getPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                            @RequestParam(value = "pageSize", required = false) Long pageSize,
                                            @RequestBody(required = false) RoleInfoVo roleInfoVo) {
        return Result.success(roleInfoService.getPage(pageNum, pageSize, roleInfoVo));
    }

    @LogRestRequest(apiName = "获取角色信息表详情")
    @Operation(summary = "获取角色信息表详情", description = "获取角色信息表详情")
    @GetMapping
    public Result<RoleInfoVo> query(@RequestParam(value = "id") String id) {
        return Result.success(roleInfoService.queryRoleInfo(id));
    }

    @LogRestRequest(apiName = "新增角色信息表")
    @AvoidRepeatableCommit
    @Operation(summary = "新增角色信息表", description = "新增角色信息表")
    @PostMapping
    public Result<String> add(@Validated({Insert.class}) @RequestBody RoleInfoVo roleInfoVo) {
        return Result.success(roleInfoService.addRoleInfo(roleInfoVo));
    }

    @LogRestRequest(apiName = "修改角色信息表")
    @Operation(summary = "修改角色信息表", description = "修改角色信息表")
    @PutMapping
    public Result<Boolean> update(@Validated({Update.class}) @RequestBody RoleInfoVo roleInfoVo) {
        return Result.success(roleInfoService.updateRoleInfo(roleInfoVo));
    }

    @LogRestRequest(apiName = "删除角色信息表")
    @Operation(summary = "删除角色信息表", description = "删除角色信息表")
    @DeleteMapping
    public Result<Boolean> delete(@RequestParam("ids") String ids) {
        return Result.success(roleInfoService.deleteRoleInfo(ids));
    }

    @LogRestRequest(apiName = "角色分配用户")
    @Operation(summary = "角色分配用户", description = "角色管理辅助入口，修改用户角色关系")
    @PostMapping("/assign-users")
    public Result<Boolean> assignUsers(@RequestBody RoleUserAssignRequest request) {
        return Result.success(roleInfoService.assignUsers(request.getRoleId(), request.getUserIds()));
    }

    @LogRestRequest(apiName = "角色分配权限")
    @Operation(summary = "角色分配权限", description = "全量替换角色权限关系")
    @PostMapping("/assign-permissions")
    public Result<Boolean> assignPermissions(@RequestBody RolePermissionAssignRequest request) {
        return Result.success(roleInfoService.assignPermissions(request.getRoleId(), request.getPermissionIds()));
    }

    @LogRestRequest(apiName = "角色分配机构")
    @Operation(summary = "角色分配机构", description = "全量替换角色机构绑定")
    @PostMapping("/assign-orgs")
    public Result<Boolean> assignOrgs(@RequestBody RoleOrgAssignRequest request) {
        return Result.success(roleInfoService.assignOrgs(request.getRoleId(), request.getOrgIds()));
    }

    @LogRestRequest(apiName = "AI智能推荐角色权限")
    @Operation(summary = "AI智能推荐角色权限", description = "根据岗位名称与职责描述推荐匹配的菜单与功能权限")
    @PostMapping("/ai-recommend-permissions")
    public Result<com.alex.api.user.roleInfo.vo.RoleAiRecommendVo> aiRecommendPermissions(@RequestBody com.alex.api.user.roleInfo.vo.RoleAiRecommendReq request) {
        return Result.success(roleAiService.recommendPermissions(request));
    }
}
