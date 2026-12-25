package com.alex.user.user.service;

import com.alex.api.user.menuInfo.vo.MenuInfoVo;
import com.alex.api.user.orgInfo.vo.OrgInfoVo;
import com.alex.api.user.userInfo.vo.TUserVo;
import com.alex.api.user.userInfo.vo.UserRegisterReq;
import com.alex.base.common.Result;
import com.alex.user.tUserLogin.entity.TUserLogin;
import com.alex.user.user.entity.TUser;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import me.zhyd.oauth.request.AuthRequest;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 管理员表 服务类
 * <p>
 * author: alex
 * createDate: 2022-12-26 17:20:38
 * description: 我是由代码生成器生成
 * version: 1.0.0
 */
public interface TUserService extends IService<TUser> {

    Page<TUserVo> getPage(Long pageNum, Long pageSize, TUserVo tUserVo);

    TUserVo queryTUser(String id);

    TUser addTUser(TUserVo tUserVo);

    TUser updateTUser(TUserVo tUserVo);

    /**
     * RBAC-BE-USER-003: 用户启停专用写路径，仅更新 status（"1"/"0"）。
     * 必须先走 assertUserAccessible；成功后失效 permission_context。
     */
    Boolean updateUserStatus(Long id, String status);

    /**
     * RBAC-BE-USER-004: 安全重置/修改用户密码。
     * 强校验权限（assertUserAccessible）、防空/防短弱密（至少6位）、统一使用加盐散列并失效权限上下文。
     */
    Boolean resetUserPassword(Long id, String newPassword);

    Boolean deleteTUser(String ids);

    Map<String, Object> login(HttpServletRequest request, String username, String password, Boolean isRemember);

    /**
     * 生成图形验证码（Base64 PNG + captchaId，Redis TTL 120s）
     */
    Map<String, String> getCaptcha();

    /**
     * 获取公开可申请入驻的有效机构列表（精简字段）
     */
    List<OrgInfoVo> listRegisterOrgs();

    /**
     * 手机号自助注册（支持新建个人/家庭机构或申请加入已有机构）
     */
    Boolean register(UserRegisterReq req);

    /**
     * Current user's visible menu tree (auth required).
     */
    List<MenuInfoVo> listCurrentUserMenus();

    List<TUserVo> getList(TUserVo tUserVo);

    TUserVo getUserByUsername(String username);

    Result<Boolean> logout(HttpServletRequest request);

    void addOnLineAdmin(TUserLogin userLogin, long expiration);

    /**
     * @param token
     * description: 校验token
     * author:      alex
     * return:      java.lang.Boolean
     */
    Boolean authToken(String token);

    Map<String, Object> refreshToken(String refreshToken);

    AuthRequest getAuthRequest(String appName);
}
