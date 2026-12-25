package com.alex.api.user.orgUserInfo.api;

import com.alex.api.user.orgUserInfo.fallback.OrgUserInfoFallbackFactory;
import com.alex.api.user.orgUserInfo.vo.OrgUserInfoVo;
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
 * description:  用户公司信息表controller
 * author:       majf
 * createDate:   2024-01-15 15:12:05
 * version:      1.0.0
 */
@Component
@FeignClient(contextId = "orgUserInfoApi", name = "alex-user-${spring.profiles.active:dev}", path = "${api.version:/api/v1}/org-user-info", configuration = FeignConfig.class, fallbackFactory = OrgUserInfoFallbackFactory.class)
public interface OrgUserInfoApi {
    @Operation(summary = "获取用户公司信息表分页", description = "获取用户公司信息表分页")
    @PostMapping(value = "page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "orgUserInfoVo")}
    )
    Result<Page<OrgUserInfoVo>> getOrgUserInfoPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                            @RequestParam(value = "pageSize", required = false) Long pageSize,
                                            @RequestBody(required = false) OrgUserInfoVo orgUserInfoVo);
    @Operation(summary = "获取用户公司信息表详情", description = "获取用户公司信息表详情")
    @GetMapping
    Result<OrgUserInfoVo> queryOrgUserInfo(@RequestParam(value = "id") String id);
    @Operation(summary = "新增用户公司信息表", description = "新增用户公司信息表")
    @PostMapping
    Result<Boolean> addOrgUserInfo(@RequestBody OrgUserInfoVo orgUserInfoVo);
    @Operation(summary = "修改用户公司信息表", description = "修改用户公司信息表")
    @PutMapping
    Result<Boolean> updateOrgUserInfo(@RequestBody OrgUserInfoVo orgUserInfoVo);
    @Operation(summary = "刪除用户公司信息表", description = "刪除用户公司信息表")
    @DeleteMapping
    Result<Boolean> deleteOrgUserInfo(@RequestParam("ids") String ids);
}