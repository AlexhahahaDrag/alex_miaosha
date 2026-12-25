package com.alex.user.tUserLogin.controller;

import com.alex.api.user.tUserLogin.vo.TUserLoginVo;
import com.alex.base.common.Result;
import com.alex.common.annotations.AvoidRepeatableCommit;
import com.alex.common.annotations.LogRestRequest;
import com.alex.common.validator.group.Insert;
import com.alex.common.validator.group.Update;
import com.alex.user.tUserLogin.service.TUserLoginService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * description: 用户登录表restApi
 * author: alex
 * createDate: 2023-02-16 14:11:55
 * version: 1.0.0
 */
@Tag(name = "用户登录表相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/userLoginInfo")
public class TUserLoginController {

    private final TUserLoginService tUserLoginService;

    @LogRestRequest(apiName = "获取用户登录表分页")
    @Operation(summary = "获取用户登录表分页", description = "获取用户登录表分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "tUserLoginVo") })
    public Result<Page<TUserLoginVo>> getPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
            @RequestParam(value = "pageSize", required = false) Long pageSize,
            @RequestBody(required = false) TUserLoginVo tUserLoginVo) {
        return Result.success(tUserLoginService.getPage(pageNum, pageSize, tUserLoginVo));
    }

    @LogRestRequest(apiName = "获取用户登录表详情")
    @Operation(summary = "获取用户登录表详情", description = "获取用户登录表详情")
    @GetMapping
    public Result<TUserLoginVo> query(@RequestParam(value = "id") String id) {
        return Result.success(tUserLoginService.queryTUserLogin(id));
    }

    @LogRestRequest(apiName = "新增用户登录表")
    @AvoidRepeatableCommit
    @Operation(summary = "新增用户登录表", description = "新增用户登录表")
    @PostMapping
    public Result<Boolean> add(@Validated({ Insert.class }) @RequestBody TUserLoginVo tUserLoginVo) {
        return Result.success(tUserLoginService.addTUserLogin(tUserLoginVo));
    }

    @LogRestRequest(apiName = "修改用户登录表")
    @Operation(summary = "修改用户登录表", description = "修改用户登录表")
    @PutMapping
    public Result<Boolean> update(@Validated({ Update.class }) @RequestBody TUserLoginVo tUserLoginVo) {
        return Result.success(tUserLoginService.updateTUserLogin(tUserLoginVo));
    }

    @LogRestRequest(apiName = "删除用户登录表")
    @Operation(summary = "删除用户登录表", description = "删除用户登录表")
    @DeleteMapping
    public Result<Boolean> delete(@RequestParam("ids") String ids) {
        return Result.success(tUserLoginService.deleteTUserLogin(ids));
    }
}
