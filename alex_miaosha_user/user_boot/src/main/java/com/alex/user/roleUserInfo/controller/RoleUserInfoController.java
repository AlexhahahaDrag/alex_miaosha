package com.alex.user.roleUserInfo.controller;

import com.alex.api.user.roleUserInfo.vo.RoleUserInfoVo;
import com.alex.base.common.Result;
import com.alex.common.annotations.AvoidRepeatableCommit;
import com.alex.common.annotations.LogRestRequest;
import com.alex.common.validator.group.Insert;
import com.alex.common.validator.group.Update;
import com.alex.user.roleUserInfo.service.RoleUserInfoService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * description:  用户角色信息表restApi
 * author:       majf
 * createDate:   2024-01-15 15:12:07
 * version:      1.0.0
 */
@Tag(name = "用户角色信息表相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/role-user-info")
public class RoleUserInfoController {

    private final RoleUserInfoService roleUserInfoService;

    @LogRestRequest(apiName = "获取用户角色信息表分页")
    @Operation(summary = "获取用户角色信息表分页", description = "获取用户角色信息表分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "roleUserInfoVo")}
    )
    public Result<Page<RoleUserInfoVo>> getPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                                @RequestParam(value = "pageSize", required = false) Long pageSize,
                                                @RequestBody(required = false) RoleUserInfoVo roleUserInfoVo) {
        return Result.success(roleUserInfoService.getPage(pageNum, pageSize, roleUserInfoVo));
    }

    @LogRestRequest(apiName = "获取用户角色信息表详情")
    @Operation(summary = "获取用户角色信息表详情", description = "获取用户角色信息表详情")
    @GetMapping
    public Result<RoleUserInfoVo> query(@RequestParam(value = "id") String id) {
        return Result.success(roleUserInfoService.queryRoleUserInfo(id));
    }

    @LogRestRequest(apiName = "新增用户角色信息表")
    @AvoidRepeatableCommit
    @Operation(summary = "新增用户角色信息表", description = "新增用户角色信息表")
    @PostMapping
    public Result<Boolean> add(@Validated({Insert.class}) @RequestBody RoleUserInfoVo roleUserInfoVo) {
        return Result.success(roleUserInfoService.addRoleUserInfo(roleUserInfoVo));
    }

    @LogRestRequest(apiName = "修改用户角色信息表")
    @Operation(summary = "修改用户角色信息表", description = "修改用户角色信息表")
    @PutMapping
    public Result<Boolean> update(@Validated({Update.class}) @RequestBody RoleUserInfoVo roleUserInfoVo) {
        return Result.success(roleUserInfoService.updateRoleUserInfo(roleUserInfoVo));
    }

    @LogRestRequest(apiName = "删除用户角色信息表")
    @Operation(summary = "删除用户角色信息表", description = "删除用户角色信息表")
    @DeleteMapping
    public Result<Boolean> delete(@RequestParam("ids") String ids) {
        return Result.success(roleUserInfoService.deleteRoleUserInfo(ids));
    }
}
