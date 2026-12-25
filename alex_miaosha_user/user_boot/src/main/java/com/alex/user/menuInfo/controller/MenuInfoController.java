package com.alex.user.menuInfo.controller;

import com.alex.api.user.menuInfo.vo.MenuInfoVo;
import com.alex.base.common.Result;
import com.alex.common.annotations.AvoidRepeatableCommit;
import com.alex.common.annotations.LogRestRequest;
import com.alex.common.validator.group.Insert;
import com.alex.common.validator.group.Update;
import com.alex.user.menuInfo.service.MenuInfoService;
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
 * description: 菜单管理表restApi
 * author: alex
 * createDate: 2023-12-19 17:34:23
 * version: 1.0.0
 */
@Tag(name = "菜单管理表相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/menu-info")
public class MenuInfoController {

    private final MenuInfoService menuInfoService;

    @LogRestRequest(apiName = "获取菜单管理表分页")
    @Operation(summary = "获取菜单管理表分页", description = "获取菜单管理表分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "menuInfoVo") })
    public Result<Page<MenuInfoVo>> getPage(
            @RequestParam(value = "pageNum", required = false) Long pageNum,
            @RequestParam(value = "pageSize", required = false) Long pageSize,
            @RequestBody(required = false) MenuInfoVo menuInfoVo) {
        return Result.success(menuInfoService.getPage(pageNum, pageSize, menuInfoVo));
    }

    @LogRestRequest(apiName = "获取菜单管理列表")
    @Operation(summary = "获取菜单管理列表", description = "获取菜单管理列表")
    @PostMapping(value = "/list")
    @Parameters({
            @Parameter(description = "查询条件", name = "menuInfoVo") })
    public Result<List<MenuInfoVo>> getList(@RequestBody(required = false) MenuInfoVo menuInfoVo) {
        return Result.success(menuInfoService.getList(menuInfoVo));
    }

    @LogRestRequest(apiName = "获取菜单树")
    @Operation(summary = "获取菜单树", description = "按 parentId 组装 children，复用数据权限过滤；可选 status；与登录态 menu_all_tree 隔离")
    @GetMapping(value = "/tree")
    @Parameters({
            @Parameter(description = "状态过滤(可选)", name = "status")
    })
    public Result<List<MenuInfoVo>> getTree(@RequestParam(value = "status", required = false) String status) {
        MenuInfoVo filter = new MenuInfoVo();
        filter.setStatus(status);
        return Result.success(menuInfoService.getTree(filter));
    }

    @LogRestRequest(apiName = "获取菜单树(POST)")
    @Operation(summary = "获取菜单树(POST)", description = "body 可带 status 等过滤条件；走 scoped getList，不写 menu_all_tree")
    @PostMapping(value = "/tree")
    public Result<List<MenuInfoVo>> getTreePost(@RequestBody(required = false) MenuInfoVo menuInfoVo) {
        return Result.success(menuInfoService.getTree(menuInfoVo));
    }

    @LogRestRequest(apiName = "获取菜单管理表详情")
    @Operation(summary = "获取菜单管理表详情", description = "获取菜单管理表详情")
    @GetMapping
    public Result<MenuInfoVo> query(@RequestParam(value = "id") String id) {
        return Result.success(menuInfoService.queryMenuInfo(id));
    }

    @LogRestRequest(apiName = "新增菜单管理表")
    @AvoidRepeatableCommit
    @Operation(summary = "新增菜单管理表", description = "新增菜单管理表")
    @PostMapping
    public Result<MenuInfoVo> add(@Validated({ Insert.class }) @RequestBody MenuInfoVo menuInfoVo) {
        return Result.success(menuInfoService.addMenuInfo(menuInfoVo));
    }

    @LogRestRequest(apiName = "修改菜单管理表")
    @Operation(summary = "修改菜单管理表", description = "修改菜单管理表")
    @PutMapping
    public Result<MenuInfoVo> update(@Validated({ Update.class }) @RequestBody MenuInfoVo menuInfoVo) {
        return Result.success(menuInfoService.updateMenuInfo(menuInfoVo));
    }

    @LogRestRequest(apiName = "删除菜单管理表")
    @Operation(summary = "刪除菜单管理", description = "刪除菜单管理")
    @DeleteMapping
    public Result<Boolean> delete(@RequestParam("ids") String ids) {
        return Result.success(menuInfoService.deleteMenuInfo(ids));
    }
}
