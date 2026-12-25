package com.alex.user.user.controller;

import com.alex.api.user.menuInfo.vo.MenuInfoVo;
import com.alex.api.user.orgInfo.vo.OrgInfoVo;
import com.alex.api.user.userInfo.vo.TUserVo;
import com.alex.api.user.userInfo.vo.UserRegisterReq;
import com.alex.base.common.Result;
import com.alex.common.annotations.AvoidRepeatableCommit;
import com.alex.common.annotations.LogRestRequest;
import com.alex.common.annotations.rate.LimitType;
import com.alex.common.annotations.rate.RateLimiter;
import com.alex.common.annotations.user.AccessLimit;
import com.alex.common.validator.group.Insert;
import com.alex.common.validator.group.Update;
import com.alex.user.user.entity.TUser;
import com.alex.user.user.service.TUserService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import me.zhyd.oauth.model.AuthCallback;
import me.zhyd.oauth.request.AuthRequest;
import me.zhyd.oauth.utils.AuthStateUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * description: 管理员表restApi
 * author: alex
 * createDate: 2022-12-26 17:20:38
 * version: 1.0.0
 */
@Tag(name = "管理员表相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/user")
public class TUserController {

    private final TUserService tUserService;

    @LogRestRequest(apiName = "获取管理员表分页")
    @Operation(summary = "获取管理员表分页", description = "获取管理员表分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "tUserVo")}
    )
    public Result<Page<TUserVo>> getPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                         @RequestParam(value = "pageSize", required = false) Long pageSize,
                                         @RequestBody(required = false) TUserVo tUserVo) {
        return Result.success(tUserService.getPage(pageNum, pageSize, tUserVo));
    }

    @LogRestRequest(apiName = "获取管理员表详情")
    @Operation(summary = "获取管理员表详情", description = "获取管理员表详情")
    @GetMapping
    public Result<TUserVo> query(@RequestParam(value = "id") String id) {
        return Result.success(tUserService.queryTUser(id));
    }

    @LogRestRequest(apiName = "新增管理员表")
    @AvoidRepeatableCommit
    @Operation(summary = "新增管理员表", description = "新增管理员表")
    @PostMapping
    public Result<TUser> add(@RequestBody @Validated({Insert.class}) TUserVo tUserVo) {
        return Result.success(tUserService.addTUser(tUserVo));
    }

    @LogRestRequest(apiName = "修改管理员表")
    @Operation(summary = "修改管理员表", description = "修改管理员表")
    @PutMapping
    public Result<TUser> update(@RequestBody @Validated({Update.class}) TUserVo tUserVo) {
        return Result.success(tUserService.updateTUser(tUserVo));
    }

    /**
     * RBAC-BE-USER-003: 用户启停专用接口。
     * 支持 query 或 body 传入 id/status；仅更新 status，不改其它字段。
     */
    @LogRestRequest(apiName = "更新用户状态")
    @Operation(summary = "更新用户状态", description = "仅更新用户启停状态（1/0）")
    @PutMapping("/status")
    @Parameters({
            @Parameter(description = "用户ID", name = "id"),
            @Parameter(description = "状态(1有效/0无效)", name = "status")
    })
    public Result<Boolean> updateStatus(@RequestParam(value = "id", required = false) String id,
                                        @RequestParam(value = "status", required = false) String status,
                                        @RequestBody(required = false) TUserVo body) {
        String resolvedId = id;
        String resolvedStatus = status;
        if (body != null) {
            if ((resolvedId == null || resolvedId.isEmpty()) && body.getId() != null) {
                resolvedId = String.valueOf(body.getId());
            }
            if ((resolvedStatus == null || resolvedStatus.isEmpty()) && body.getStatus() != null) {
                resolvedStatus = body.getStatus();
            }
        }
        Long userId = resolvedId == null || resolvedId.isEmpty() ? null : Long.valueOf(resolvedId);
        return Result.success(tUserService.updateUserStatus(userId, resolvedStatus));
    }

    /**
     * RBAC-BE-USER-004: 用户重置密码专用接口。
     * 支持 query 或 body 传入 id/newPassword；仅更新密码，不改其它字段。
     */
    @LogRestRequest(apiName = "重置用户密码")
    @Operation(summary = "重置用户密码", description = "管理员重置用户密码（至少6位）")
    @PutMapping("/password/reset")
    @Parameters({
            @Parameter(description = "用户ID", name = "id"),
            @Parameter(description = "新密码", name = "newPassword")
    })
    public Result<Boolean> resetPassword(@RequestParam(value = "id", required = false) String id,
                                         @RequestParam(value = "newPassword", required = false) String newPassword,
                                         @RequestBody(required = false) TUserVo body) {
        String resolvedId = id;
        String resolvedPassword = newPassword;
        if (body != null) {
            if ((resolvedId == null || resolvedId.isEmpty()) && body.getId() != null) {
                resolvedId = String.valueOf(body.getId());
            }
            if ((resolvedPassword == null || resolvedPassword.isEmpty()) && body.getPassword() != null) {
                resolvedPassword = body.getPassword();
            }
        }
        Long userId = resolvedId == null || resolvedId.isEmpty() ? null : Long.valueOf(resolvedId);
        return Result.success(tUserService.resetUserPassword(userId, resolvedPassword));
    }

    @LogRestRequest(apiName = "刪除管理员表")
    @Operation(summary = "刪除管理员表", description = "刪除管理员表")
    @DeleteMapping
    public Result<Boolean> delete(@RequestParam("ids") String ids) {
        return Result.success(tUserService.deleteTUser(ids));
    }

    @LogRestRequest(apiName = "用户登录")
    @RateLimiter(limitType = LimitType.IP, count = 5, time = 60, message = "登录过于频繁，请稍后再试")
    @AccessLimit()
    @PostMapping("/login")
    @Operation(summary = "登录")
    @Parameters({
            @Parameter(description = "用户名称", name = "username"),
            @Parameter(description = "密码", name = "password"),
            @Parameter(description = "是否记住我", name = "isRememberMe")
    })
    public Result<Map<String, Object>> doLogin(HttpServletRequest request,
                                               @RequestParam(value = "username", required = false) String username,
                                               @RequestParam(value = "password", required = false) String password,
                                               @RequestParam(value = "isRememberMe", required = false) Boolean isRememberMe) {
        return Result.success(tUserService.login(request, username, password, isRememberMe));
    }

    @LogRestRequest(apiName = "获取图形验证码")
    @RateLimiter(limitType = LimitType.IP, count = 20, time = 60, message = "获取验证码过于频繁，请稍后再试")
    @GetMapping("/captcha")
    @Operation(summary = "获取注册图形验证码")
    public Result<Map<String, String>> getCaptcha() {
        return Result.success(tUserService.getCaptcha());
    }

    @LogRestRequest(apiName = "获取注册可选机构列表")
    @GetMapping("/register/orgs")
    @Operation(summary = "获取注册可选机构列表")
    public Result<List<OrgInfoVo>> listRegisterOrgs() {
        return Result.success(tUserService.listRegisterOrgs());
    }

    @LogRestRequest(apiName = "手机号自助注册")
    @AvoidRepeatableCommit
    @RateLimiter(limitType = LimitType.IP, count = 5, time = 60, message = "注册请求过于频繁，请稍后再试")
    @PostMapping("/register")
    @Operation(summary = "手机号自助注册")
    public Result<Boolean> register(@RequestBody UserRegisterReq req) {
        return Result.success(tUserService.register(req));
    }

    @LogRestRequest(apiName = "获取当前用户可见菜单")
    @GetMapping("/menus")
    @Operation(summary = "当前用户可见菜单树", description = "需登录；按权限裁剪，不含匿名全树")
    public Result<List<MenuInfoVo>> listCurrentUserMenus() {
        return Result.success(tUserService.listCurrentUserMenus());
    }

    @LogRestRequest(apiName = "第三方登录渲染")
    @GetMapping("/third/{appName}")
    public void renderAuth(@PathVariable String appName, HttpServletResponse response) throws IOException {
        AuthRequest authRequest = tUserService.getAuthRequest(appName);
        response.sendRedirect(authRequest.authorize(AuthStateUtils.createState()));
    }

    @LogRestRequest(apiName = "第三方登录回调")
    @GetMapping("/callback")
    public Object login(AuthCallback callback) {
        AuthRequest authRequest = tUserService.getAuthRequest("baidu");
        return authRequest.login(callback);
    }

    @LogRestRequest(apiName = "用户登出")
    @PostMapping("/logout")
    @Operation(summary = "登出")
    public Result<Boolean> logout(HttpServletRequest request) {
        return tUserService.logout(request);
    }

    @LogRestRequest(apiName = "刷新访问Token")
    @PostMapping("/refreshToken")
    @Operation(summary = "使用 refreshToken 换取新 token")
    public Result<Map<String, Object>> refreshToken(
            @RequestParam(value = "refreshToken", required = false) String refreshToken,
            @RequestBody(required = false) Map<String, String> body) {
        String resolvedToken = refreshToken;
        if ((resolvedToken == null || resolvedToken.isBlank()) && body != null) {
            resolvedToken = body.get("refreshToken");
        }
        return Result.success(tUserService.refreshToken(resolvedToken));
    }

    @LogRestRequest(apiName = "获取管理员列表")
    @Operation(summary = "获取管理员列表", description = "获取管理员列表")
    @PostMapping(value = "/list")
    @Parameters({
            @Parameter(description = "查询条件", name = "tUserVo")}
    )
    public Result<List<TUserVo>> getList(@RequestBody(required = false) TUserVo tUserVo) {
        return Result.success(tUserService.getList(tUserVo));
    }

    @LogRestRequest(apiName = "获取用户详情")
    @Operation(summary = "获取用户详情", description = "获取用户详情")
    @GetMapping(value = "/getUserInfo")
    @Parameters({
            @Parameter(description = "用户名", name = "username")}
    )
    public TUserVo getUserByUsername(@RequestParam(value = "username") String username) {
        return tUserService.getUserByUsername(username);
    }

    @LogRestRequest(apiName = "根据token 校验用户权限")
    @Operation(summary = "根据token 校验用户权限", description = "根据token 校验用户权限")
    @GetMapping(value = "/authToken")
    @Parameters({
            @Parameter(description = "token", name = "token")}
    )
    public Result<Boolean> authToken(@RequestParam(value = "token") String token) {
        return Result.success(tUserService.authToken(token));
    }
}
