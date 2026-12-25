package com.alex.api.user.menuInfo.api;

import com.alex.api.user.menuInfo.fallback.MenuInfoFallbackFactory;
import com.alex.api.user.menuInfo.vo.MenuInfoVo;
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
 * description:  菜单管理表controller
 * author:       alex
 * createDate:   2023-12-19 17:34:23
 * version:      1.0.0
 */
@Component
@FeignClient(contextId = "menuInfoApi", name = "alex-user-${spring.profiles.active:dev}", path = "${api.version:/api/v1}/menu-info", configuration = FeignConfig.class, fallbackFactory = MenuInfoFallbackFactory.class)
public interface MenuInfoApi {
    @Operation(summary = "获取菜单管理表分页", description = "获取菜单管理表分页")
    @PostMapping(value = "page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "menuInfoVo")}
    )
    Result<Page<MenuInfoVo>> getMenuInfoPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                            @RequestParam(value = "pageSize", required = false) Long pageSize,
                                            @RequestBody(required = false) MenuInfoVo menuInfoVo);
    @Operation(summary = "获取菜单管理表详情", description = "获取菜单管理表详情")
    @GetMapping
    Result<MenuInfoVo> queryMenuInfo(@RequestParam(value = "id") String id);
    @Operation(summary = "修改菜单管理表", description = "修改菜单管理表")
    @PutMapping
    Result<Boolean> updateMenuInfo(@RequestBody MenuInfoVo menuInfoVo);
    @Operation(summary = "刪除菜单管理表", description = "刪除菜单管理表")
    @DeleteMapping
    Result<Boolean> deleteMenuInfo(@RequestParam("ids") String ids);
}