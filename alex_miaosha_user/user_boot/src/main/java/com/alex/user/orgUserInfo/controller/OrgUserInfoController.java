package com.alex.user.orgUserInfo.controller;

import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;
import com.alex.common.annotations.AvoidRepeatableCommit;
import com.alex.common.annotations.LogRestRequest;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.alex.common.validator.group.Insert;
import com.alex.common.validator.group.Update;
import org.springframework.validation.annotation.Validated;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;

import com.alex.api.user.orgUserInfo.vo.OrgUserInfoVo;
import com.alex.base.common.Result;
import org.springframework.web.bind.annotation.RequestMapping;
import com.alex.user.orgUserInfo.service.OrgUserInfoService;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * description:  用户公司信息表restApi
 * author:       majf
 * createDate:   2024-01-15 15:12:05
 * version:      1.0.0
 */
@Tag(name = "用户公司信息表相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/org-user-info")
public class OrgUserInfoController {

    private final OrgUserInfoService orgUserInfoService;

    @LogRestRequest(apiName = "获取用户公司信息表分页")
    @Operation(summary = "获取用户公司信息表分页", description = "获取用户公司信息表分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "orgUserInfoVo")}
    )
    public Result<Page<OrgUserInfoVo>> getPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                                @RequestParam(value = "pageSize", required = false) Long pageSize,
                                                @RequestBody(required = false) OrgUserInfoVo orgUserInfoVo) {
        return Result.success(orgUserInfoService.getPage(pageNum, pageSize, orgUserInfoVo));
    }

    @LogRestRequest(apiName = "获取用户公司信息表详情")
    @Operation(summary = "获取用户公司信息表详情", description = "获取用户公司信息表详情")
    @GetMapping
    public Result<OrgUserInfoVo> query(@RequestParam(value = "id") Long id) {
        return Result.success(orgUserInfoService.queryOrgUserInfo(id));
    }

    @LogRestRequest(apiName = "新增用户公司信息表")
    @AvoidRepeatableCommit
    @Operation(summary = "新增用户公司信息表", description = "等价 assignSingleOrg：单用户唯一有效机构")
    @PostMapping
    public Result<Boolean> add(@Validated({Insert.class}) @RequestBody OrgUserInfoVo orgUserInfoVo) {
        return Result.success(orgUserInfoService.addOrgUserInfo(orgUserInfoVo));
    }

    @LogRestRequest(apiName = "修改用户公司信息表")
    @Operation(summary = "修改用户公司信息表", description = "status=有效时等价 assignSingleOrg，避免多有效机构")
    @PutMapping
    public Result<Boolean> update(@Validated({Update.class}) @RequestBody OrgUserInfoVo orgUserInfoVo) {
        return Result.success(orgUserInfoService.updateOrgUserInfo(orgUserInfoVo));
    }

    @LogRestRequest(apiName = "删除用户公司信息表")
    @Operation(summary = "删除用户公司信息表", description = "删除用户公司信息表")
    @DeleteMapping
    public Result<Boolean> delete(@RequestParam("ids") String ids) {
        return Result.success(orgUserInfoService.deleteOrgUserInfo(ids));
    }

    @LogRestRequest(apiName = "移除用户机构归属")
    @Operation(summary = "移除用户机构归属", description = "将用户从指定机构移除（失效并清理权限缓存）")
    @DeleteMapping("/unassign")
    public Result<Boolean> unassign(@RequestParam("userId") Long userId, @RequestParam("orgId") Long orgId) {
        return Result.success(orgUserInfoService.unassignUser(userId, orgId));
    }

    @LogRestRequest(apiName = "查询机构待审核入驻申请列表")
    @Operation(summary = "查询机构待审核入驻申请列表", description = "查询指定机构下待审核(status=0, summary=APPLY)的成员申请")
    @GetMapping("/pending")
    public Result<List<OrgUserInfoVo>> listPending(@RequestParam("orgId") Long orgId) {
        return Result.success(orgUserInfoService.listPendingApplications(orgId));
    }

    @LogRestRequest(apiName = "审核机构入驻申请")
    @AvoidRepeatableCommit
    @Operation(summary = "审核机构入驻申请", description = "通过或拒绝用户的机构入驻申请")
    @PostMapping("/audit")
    public Result<Boolean> audit(@RequestBody OrgUserInfoVo body) {
        Long orgId = body != null && body.getOrgId() != null && !body.getOrgId().isBlank()
                ? Long.valueOf(body.getOrgId().trim()) : null;
        Long userId = body != null && body.getUserId() != null && !body.getUserId().isBlank()
                ? Long.valueOf(body.getUserId().trim()) : null;
        Boolean approved = body == null ? null : body.getApproved();
        return Result.success(orgUserInfoService.auditApplication(orgId, userId, approved));
    }
}
