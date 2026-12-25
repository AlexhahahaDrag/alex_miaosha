package com.alex.api.user.orgInfo.api;

import com.alex.api.user.orgInfo.fallback.OrgInfoFallbackFactory;
import com.alex.api.user.orgInfo.vo.OrgInfoVo;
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
 * description:  机构表controller
 * author:       alex
 * createDate:   2023-12-15 12:00:32
 * version:      1.0.0
 */
@Component
@FeignClient(contextId = "orgInfoApi", name = "alex-user-${spring.profiles.active:dev}", path = "${api.version:/api/v1}/org-info", configuration = FeignConfig.class, fallbackFactory = OrgInfoFallbackFactory.class)
public interface OrgInfoApi {
    @Operation(summary = "获取机构表分页", description = "获取机构表分页")
    @PostMapping(value = "page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "orgInfoVo")}
    )
    Result<Page<OrgInfoVo>> getOrgInfoPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                            @RequestParam(value = "pageSize", required = false) Long pageSize,
                                            @RequestBody(required = false) OrgInfoVo orgInfoVo);
    @Operation(summary = "获取机构表详情", description = "获取机构表详情")
    @GetMapping
    Result<OrgInfoVo> queryOrgInfo(@RequestParam(value = "id") String id);
    @Operation(summary = "新增机构表", description = "新增机构表")
    @PostMapping
    Result<Boolean> addOrgInfo(@RequestBody OrgInfoVo orgInfoVo);
    @Operation(summary = "修改机构表", description = "修改机构表")
    @PutMapping
    Result<Boolean> updateOrgInfo(@RequestBody OrgInfoVo orgInfoVo);
    @Operation(summary = "刪除机构表", description = "刪除机构表")
    @DeleteMapping
    Result<Boolean> deleteOrgInfo(@RequestParam("ids") String ids);
}