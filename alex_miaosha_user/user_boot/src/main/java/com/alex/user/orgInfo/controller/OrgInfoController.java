package com.alex.user.orgInfo.controller;

import com.alex.api.user.orgInfo.vo.OrgInfoVo;
import com.alex.base.common.Result;
import com.alex.common.annotations.AvoidRepeatableCommit;
import com.alex.common.annotations.LogRestRequest;
import com.alex.common.validator.group.Insert;
import com.alex.common.validator.group.Update;
import com.alex.user.orgInfo.service.OrgInfoService;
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
 * description:  机构表restApi
 * author:       alex
 * createDate:   2023-12-15 12:00:32
 * version:      1.0.0
 */
@Tag(name = "机构表相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/org-info")
public class OrgInfoController {

    private final OrgInfoService orgInfoService;

    @LogRestRequest(apiName = "获取机构表分页")
    @Operation(summary = "获取机构表分页", description = "获取机构表分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "orgInfoVo")}
    )
    public Result<Page<OrgInfoVo>> getPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                            @RequestParam(value = "pageSize", required = false) Long pageSize,
                                            @RequestBody(required = false) OrgInfoVo orgInfoVo) {
        return Result.success(orgInfoService.getPage(pageNum, pageSize, orgInfoVo));
    }


    @LogRestRequest(apiName = "获取机构树(POST)")
    @Operation(summary = "获取机构树(POST)", description = "body 可带 status 等过滤条件")
    @PostMapping(value = "/tree")
    public Result<List<OrgInfoVo>> getTreePost(@RequestBody(required = false) OrgInfoVo orgInfoVo) {
        return Result.success(orgInfoService.getTree(orgInfoVo));
    }

    @LogRestRequest(apiName = "获取机构表详情")
    @Operation(summary = "获取机构表详情", description = "获取机构表详情")
    @GetMapping
    public Result<OrgInfoVo> query(@RequestParam(value = "id") String id) {
        return Result.success(orgInfoService.queryOrgInfo(id));
    }

    @LogRestRequest(apiName = "新增机构表")
    @AvoidRepeatableCommit
    @Operation(summary = "新增机构表", description = "新增机构表")
    @PostMapping
    public Result<Boolean> add(@Validated({Insert.class}) @RequestBody OrgInfoVo orgInfoVo) {
        return Result.success(orgInfoService.addOrgInfo(orgInfoVo));
    }

    @LogRestRequest(apiName = "修改机构表")
    @Operation(summary = "修改机构表", description = "修改机构表")
    @PutMapping
    public Result<Boolean> update(@Validated({Update.class}) @RequestBody OrgInfoVo orgInfoVo) {
        return Result.success(orgInfoService.updateOrgInfo(orgInfoVo));
    }

    @LogRestRequest(apiName = "删除机构表")
    @Operation(summary = "删除机构表", description = "删除机构表")
    @DeleteMapping
    public Result<Boolean> delete(@RequestParam("ids") String ids) {
        return Result.success(orgInfoService.deleteOrgInfo(ids));
    }
}
