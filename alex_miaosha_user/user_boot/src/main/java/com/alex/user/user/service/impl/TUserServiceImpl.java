package com.alex.user.user.service.impl;

import com.alex.api.oss.fileInfo.api.OssApi;
import com.alex.api.oss.fileInfo.vo.FileInfoVo;
import com.alex.api.user.menuInfo.vo.MenuInfoVo;
import com.alex.api.user.orgInfo.vo.OrgInfoVo;
import com.alex.api.user.rbac.RbacRoleCodes;
import com.alex.api.user.roleInfo.vo.RoleInfoVo;
import com.alex.api.user.userInfo.UserUtils;
import com.alex.api.user.userInfo.vo.OnlineAdmin;
import com.alex.api.user.userInfo.vo.TUserVo;
import com.alex.api.user.userInfo.vo.UserPermissionContextVo;
import com.alex.api.user.userInfo.vo.UserRegisterReq;
import com.alex.base.common.Result;
import com.alex.base.constants.SysConf;
import com.alex.base.enums.ResultEnum;
import com.alex.common.constants.message.MessageConf;
import com.alex.common.constants.redis.RedisConstants;
import com.alex.common.enums.EStatus;
import com.alex.common.exception.SystemException;
import com.alex.common.exception.UserException;
import com.alex.common.redis.key.LoginKey;
import com.alex.common.utils.date.DateUtils;
import com.alex.common.utils.ip.IpUtils;
import com.alex.common.utils.redis.RedisUtils;
import com.alex.common.utils.string.StringUtils;
import com.alex.user.config.properties.OAuthProperties;
import com.alex.user.online.service.OnlineUserService;
import com.alex.user.orgInfo.entity.OrgInfo;
import com.alex.user.orgInfo.mapper.OrgInfoMapper;
import com.alex.user.orgUserInfo.service.OrgUserInfoService;
import com.alex.user.rbac.service.PermissionContextCacheService;
import com.alex.user.rbac.service.UserDeleteCleanupService;
import com.alex.user.rbac.service.UserPermissionContextService;
import com.alex.user.roleInfo.entity.RoleInfo;
import com.alex.user.roleInfo.mapper.RoleInfoMapper;
import com.alex.user.roleUserInfo.service.RoleUserInfoService;
import com.alex.user.tUserLogin.entity.TUserLogin;
import com.alex.user.token.service.TokenRefreshService;
import com.alex.user.user.entity.TUser;
import com.alex.user.user.mapper.TUserMapper;
import com.alex.user.user.service.TUserService;
import com.alex.user.utils.jwt.Audience;
import com.alex.user.utils.jwt.JwtTokenUtils;
import com.alex.user.utils.security.SecurityUserFactory;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.zhyd.oauth.config.AuthConfig;
import me.zhyd.oauth.enums.scope.AuthBaiduScope;
import me.zhyd.oauth.request.AuthBaiduRequest;
import me.zhyd.oauth.request.AuthRequest;
import me.zhyd.oauth.request.AuthWeChatMpRequest;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StopWatch;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * <p>
 * <p>
 * description: 管理员表服务实现类
 * author: alex
 * createDate: 2022-12-26 17:20:38
 * version: 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TUserServiceImpl extends ServiceImpl<TUserMapper, TUser> implements TUserService {

    private static final PasswordEncoder BCRYPT_ENCODER = new BCryptPasswordEncoder();

    private static final int MAX_LOGIN_RETRY_LIMIT = 5;

    private static final String CAPTCHA_CHARS = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ";

    private static final long CAPTCHA_TTL_SECONDS = 120L;

    private static final String MOBILE_REGEX = "^1[3-9]\\d{9}$";

    private static final String REFRESH_TOKEN_FIELD = "refreshToken";
    private static final String UUID_TOKEN_FIELD = "uuidToken";
    private static final String SESSION_USERNAME_FIELD = "username";
    private static final String SESSION_REMEMBER_FIELD = "isRemember";
    private static final long DEFAULT_REFRESH_TTL_SECONDS = 1296000L;

    private final TUserMapper tUserMapper;

    private final RedisUtils redisUtils;

    private final JwtTokenUtils jwtTokenUtils;

    private final Audience audience;

    private final OssApi ossApi;

    private final UserUtils userUtils;

    private final OrgUserInfoService orgUserInfoService;

    private final RoleUserInfoService roleUserInfoService;

    // C2 修复：syncUserRbacAssignments 需要对请求体里的 roleIds 做归属校验，
    // 复用已挂 @DataPermission 的 queryRoleInfo，而不是新起一套判断逻辑。
    private final RoleInfoMapper roleInfoMapper;

    private final TokenRefreshService tokenRefreshService;

    private final OnlineUserService onlineUserService;

    @Qualifier("asyncTaskExecutor")
    private final Executor asyncTaskExecutor;

    private final UserPermissionContextService userPermissionContextService;

    private final UserDeleteCleanupService userDeleteCleanupService;

    // RBAC-BE-RELATION-002: permission_context 主动失效统一走 helper（行为不变，去重）
    private final PermissionContextCacheService permissionContextCacheService;

    private final ObjectProvider<ObjectMapper> objectMapper;

    private final OAuthProperties oauthProperties;

    private final OrgInfoMapper orgInfoMapper;

    @Override
    public Page<TUserVo> getPage(Long pageNum, Long pageSize, TUserVo tUserVo) {
        TUserVo curUser = userUtils.getLoginUser();
        if (curUser != null) {
            log.info("当前用户:{}", curUser.getNickName());
        }
        Page<TUserVo> page = new Page<>(pageNum == null ? 1 : pageNum, pageSize == null ? 10 : pageSize);
        Page<TUserVo> userPage = tUserMapper.getPage(page, tUserVo);
        List<TUserVo> records = userPage.getRecords();
        if (records == null || records.isEmpty()) {
            return userPage;
        }
        setAvatarUrls(records);
        records.forEach(this::populateRoleInfo);
        return userPage;
    }

    private void populateRoleInfo(TUserVo record) {
        if (record == null || record.getId() == null) {
            return;
        }
        List<RoleInfoVo> roleList = roleUserInfoService.getRoleInfoList(record.getId(), false);
        record.setRoleInfoVoList(roleList);
        if (roleList == null || roleList.isEmpty()) {
            return;
        }
        if (StringUtils.isEmpty(record.getRoleName())) {
            record.setRoleName(roleList.stream()
                    .map(RoleInfoVo::getRoleName)
                    .filter(StringUtils::isNotEmpty)
                    .collect(Collectors.joining(",")));
        }
        if (StringUtils.isEmpty(record.getRoleCode())) {
            record.setRoleCode(roleList.stream()
                    .map(RoleInfoVo::getRoleCode)
                    .filter(StringUtils::isNotEmpty)
                    .collect(Collectors.joining(",")));
        }
    }

    @Override
    public TUserVo queryTUser(String id) {
        TUserVo user = tUserMapper.queryTUser(id);
        setAvatarUrls(user);
        if (user != null && user.getId() != null) {
            applyPermissionContext(user, userPermissionContextService.buildContext(user.getId()));
            if (user.getOrgId() == null && user.getOrgInfoVo() != null) {
                user.setOrgId(user.getOrgInfoVo().getId());
                user.setOrgName(user.getOrgInfoVo().getOrgName());
            }
            if (user.getRoleIds() == null || user.getRoleIds().isEmpty()) {
                user.setRoleIds(user.getRoleInfoVoList() == null ? Collections.emptyList()
                        : user.getRoleInfoVoList().stream().map(RoleInfoVo::getId).toList());
            }
            if (StringUtils.isEmpty(user.getRoleName()) && user.getRoleInfoVoList() != null && !user.getRoleInfoVoList().isEmpty()) {
                user.setRoleName(user.getRoleInfoVoList().stream()
                        .map(RoleInfoVo::getRoleName)
                        .filter(StringUtils::isNotEmpty)
                        .collect(Collectors.joining(",")));
            }
            List<com.alex.user.orgUserInfo.entity.OrgUserInfo> activeOrgRows = orgUserInfoService.list(
                    com.baomidou.mybatisplus.core.toolkit.Wrappers.<com.alex.user.orgUserInfo.entity.OrgUserInfo>lambdaQuery()
                            .eq(com.alex.user.orgUserInfo.entity.OrgUserInfo::getUserId, String.valueOf(user.getId()))
                            .eq(com.alex.user.orgUserInfo.entity.OrgUserInfo::getStatus, SysConf.VALID_STATUS));
            if (activeOrgRows != null) {
                List<Long> auxOrgIds = activeOrgRows.stream()
                        .filter(row -> "AUXILIARY".equalsIgnoreCase(row.getSummary()) && row.getOrgId() != null)
                        .map(row -> Long.valueOf(row.getOrgId()))
                        .toList();
                user.setAuxiliaryOrgIds(auxOrgIds);
            }
        }
        return user;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TUser addTUser(TUserVo tUserVo) {
        Map<String, Object> map = getStringObjectMap(tUserVo);
        // 校验username,mobile,email
        judgeField(map, null);
        TUser tUser = new TUser();
        BeanUtils.copyProperties(tUserVo, tUser, "password");
        String password = tUserVo.getPassword() == null ? audience.getDefaultPassword() : tUserVo.getPassword();
        tUser.setPassword(BCRYPT_ENCODER.encode(password + tUserVo.getUsername()));
        tUserMapper.insert(tUser);
        syncUserRbacAssignments(tUser.getId(), tUserVo);
        return tUser;
    }

    @NotNull
    private static Map<String, Object> getStringObjectMap(TUserVo tUserVo) {
        String username = tUserVo.getUsername();
        String mobile = tUserVo.getMobile();
        String email = tUserVo.getEmail();
        if (StringUtils.isEmpty(email) && StringUtils.isEmpty(mobile)) {
            throw new UserException(ResultEnum.USER_NO_MOBILE_EMAIL);
        }
        Map<String, Object> map = new HashMap<>();
        if (StringUtils.isNotEmpty(username)) {
            map.put(SysConf.USERNAME, username);
        }
        if (StringUtils.isNotEmpty(email)) {
            map.put(SysConf.EMAIL, email);
        }
        if (StringUtils.isNotEmpty(mobile)) {
            map.put(SysConf.MOBILE, mobile);
        }
        return map;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TUser updateTUser(TUserVo tUserVo) {
        assertUserAccessible(tUserVo == null ? null : tUserVo.getId());
        Map<String, Object> map = new HashMap<>();
        if (StringUtils.isNotEmpty(tUserVo.getUsername())) {
            map.put(SysConf.USERNAME, tUserVo.getUsername());
        }
        if (StringUtils.isNotEmpty(tUserVo.getEmail())) {
            map.put(SysConf.EMAIL, tUserVo.getEmail());
        }
        if (StringUtils.isNotEmpty(tUserVo.getMobile())) {
            map.put(SysConf.MOBILE, tUserVo.getMobile());
        }
        // 校验username,mobile,email
        judgeField(map, tUserVo.getId());
        TUser tUser = new TUser();
        BeanUtils.copyProperties(tUserVo, tUser, "password");
        tUserMapper.updateById(tUser);
        syncUserRbacAssignments(tUser.getId(), tUserVo);
        return tUser;
    }

    /**
     * RBAC-BE-USER-003: 专用启停接口——只写 status，避免走完整编辑表单误改其它字段。
     * UpdateWrapper 保证 SET 子句仅含 status；归属校验与 updateTUser 共用 assertUserAccessible。
     * 使用列名（非 lambda）以便单测无需初始化 MyBatis-Plus TableInfo 缓存。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateUserStatus(Long id, String status) {
        assertUserAccessible(id);
        if (!SysConf.VALID_STATUS.equals(status) && !SysConf.INVALID_STATUS.equals(status)) {
            throw new SystemException(ResultEnum.PARAM_ERROR, "状态只能为1或0");
        }
        UpdateWrapper<TUser> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", id).set("status", status);
        int rows = tUserMapper.update(null, wrapper);
        if (rows > 0) {
            permissionContextCacheService.invalidate(id);
            log.info("用户 {} 状态更新为 {}，已失效 permission_context", id, status);
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    /**
     * RBAC-BE-USER-004: 安全重置/修改用户密码。
     * 强校验权限（assertUserAccessible）、防空/防短弱密（至少6位）、统一使用加盐散列并失效权限上下文。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean resetUserPassword(Long id, String newPassword) {
        assertUserAccessible(id);
        if (StringUtils.isBlank(newPassword) || newPassword.trim().length() < 6) {
            throw new SystemException(ResultEnum.PARAM_ERROR, "密码不能为空且长度不能少于6位");
        }
        TUser target = tUserMapper.selectById(id);
        if (target == null) {
            throw new SystemException(ResultEnum.PARAM_ERROR, "目标用户不存在");
        }
        String encoded = BCRYPT_ENCODER.encode(newPassword.trim() + target.getUsername());
        UpdateWrapper<TUser> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", id).set("password", encoded);
        int rows = tUserMapper.update(null, wrapper);
        if (rows > 0) {
            permissionContextCacheService.invalidate(id);
            log.info("用户 {} 密码重置成功，已失效 permission_context", id);
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    private void syncUserRbacAssignments(Long userId, TUserVo tUserVo) {
        if (userId == null || tUserVo == null) {
            return;
        }
        if (tUserVo.getOrgId() != null || tUserVo.getAuxiliaryOrgIds() != null) {
            orgUserInfoService.syncUserOrgs(userId, tUserVo.getOrgId(), tUserVo.getAuxiliaryOrgIds());
        }
        if (tUserVo.getRoleIds() != null) {
            // C2 修复：请求体里的 roleIds 此前完全不校验归属，机构管理员可在编辑用户时
            // 顺手塞进 super_super 的角色 id 把目标用户变成超管。
            assertRoleIdsGrantable(tUserVo.getRoleIds());
            roleUserInfoService.assignRoles(userId, tUserVo.getRoleIds());
        }
        // 清理权限上下文缓存：统一走 PermissionContextCacheService（RBAC-BE-RELATION-002 helper）
        permissionContextCacheService.invalidate(userId);
        log.info("清理用户 {} 的权限上下文缓存", userId);
    }

    /**
     * C2 修复：校验请求体中要授予的 roleIds 是否可授予。
     * 1) 归属校验——非超管只能授予自己数据范围内可见的角色（复用已挂注解的 queryRoleInfo，
     * 越权/不存在返回 null 即拒绝，文案含"无权"）；
     * 2) 硬性规则——非超管一律不得授予 super_super 角色，即使该角色行恰好在其可见范围内。
     * 超管登录不受限制。
     */
    private void assertRoleIdsGrantable(List<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return;
        }
        TUserVo loginUser = userUtils.getLoginUser();
        if (loginUser == null) {
            // 与 assertUserAccessible 保持一致的 fail-closed 语义
            throw new SystemException(ResultEnum.PARAM_ERROR, "无权访问：登录上下文不可用");
        }
        if (isSuperAdminLogin(loginUser)) {
            return;
        }
        for (Long roleId : roleIds) {
            if (roleId == null) {
                continue;
            }
            RoleInfoVo visible = roleInfoMapper.queryRoleInfo(String.valueOf(roleId));
            if (visible == null) {
                throw new SystemException(ResultEnum.PARAM_ERROR, "无权授予其他机构的角色");
            }
            if (RbacRoleCodes.SUPER.equals(visible.getRoleCode())) {
                throw new SystemException(ResultEnum.PARAM_ERROR, "无权授予超级管理员角色");
            }
        }
    }

    /**
     * Write-path ownership guard: non-super users must pass a scoped queryTUser
     * before update/delete. Null means outside data scope — never silent success.
     */
    private void assertUserAccessible(Long id) {
        if (id == null) {
            throw new SystemException(ResultEnum.PARAM_ERROR, "用户ID不能为空");
        }
        TUserVo loginUser = userUtils.getLoginUser();
        if (loginUser == null) {
            // I1 修复：登录上下文不可用时必须 fail-closed，不能默认放行。
            throw new SystemException(ResultEnum.PARAM_ERROR, "无权访问：登录上下文不可用");
        }
        if (isSuperAdminLogin(loginUser)) {
            return;
        }
        TUserVo visible = tUserMapper.queryTUser(String.valueOf(id));
        if (visible == null) {
            throw new SystemException(ResultEnum.PARAM_ERROR, "无权访问其他机构的用户");
        }
    }

    private static boolean isSuperAdminLogin(TUserVo loginUser) {
        if (loginUser == null) {
            return false;
        }
        UserPermissionContextVo context = loginUser.getPermissionContext();
        if (context != null && Boolean.TRUE.equals(context.getSuperAdmin())) {
            return true;
        }
        List<RoleInfoVo> roles = loginUser.getRoleInfoVoList();
        if (roles == null || roles.isEmpty()) {
            return false;
        }
        for (RoleInfoVo role : roles) {
            if (role != null && RbacRoleCodes.SUPER.equals(role.getRoleCode())) {
                return true;
            }
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteTUser(String ids) {
        if (StringUtils.isEmpty(ids)) {
            return true;
        }
        List<String> idArr = Arrays.stream(ids.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
        if (idArr.isEmpty()) {
            return true;
        }
        for (String userId : idArr) {
            assertUserAccessible(Long.valueOf(userId));
        }
        tUserMapper.deleteByIds(idArr);
        for (String userId : idArr) {
            userDeleteCleanupService.cleanupAfterUserDeleted(userId);
        }
        return true;
    }

    @Override
    public Map<String, String> getCaptcha() {
        String captchaId = StringUtils.getUUID();
        ThreadLocalRandom random = ThreadLocalRandom.current();
        StringBuilder codeBuilder = new StringBuilder(4);
        for (int i = 0; i < 4; i++) {
            codeBuilder.append(CAPTCHA_CHARS.charAt(random.nextInt(CAPTCHA_CHARS.length())));
        }
        String code = codeBuilder.toString();
        redisUtils.setEx(LoginKey.loginCaptcha, captchaId, code, CAPTCHA_TTL_SECONDS, TimeUnit.SECONDS);

        int width = 120;
        int height = 40;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(245, 247, 250));
            g.fillRect(0, 0, width, height);

            // 绘制轻量干扰线
            for (int i = 0; i < 6; i++) {
                g.setColor(new Color(180 + random.nextInt(55), 185 + random.nextInt(50), 195 + random.nextInt(50)));
                int x1 = random.nextInt(width);
                int y1 = random.nextInt(height);
                int x2 = random.nextInt(width);
                int y2 = random.nextInt(height);
                g.drawLine(x1, y1, x2, y2);
            }

            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
            for (int i = 0; i < code.length(); i++) {
                g.setColor(new Color(30 + random.nextInt(100), 40 + random.nextInt(100), 80 + random.nextInt(120)));
                int x = 16 + i * 24;
                int y = 27 + random.nextInt(6) - 3;
                double theta = (random.nextDouble() - 0.5) * 0.35;
                g.rotate(theta, x, y);
                g.drawString(String.valueOf(code.charAt(i)), x, y);
                g.rotate(-theta, x, y);
            }
        } finally {
            g.dispose();
        }

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", baos);
            String base64Image = "data:image/png;base64," + Base64.getEncoder().encodeToString(baos.toByteArray());
            Map<String, String> data = new HashMap<>(4);
            data.put("captchaId", captchaId);
            data.put("image", base64Image);
            return data;
        } catch (Exception e) {
            log.error("生成图形验证码失败", e);
            throw new SystemException(ResultEnum.SYSTEM_ERROR, "生成图形验证码失败");
        }
    }

    @Override
    public List<OrgInfoVo> listRegisterOrgs() {
        if (orgInfoMapper == null) {
            return Collections.emptyList();
        }
        List<OrgInfo> orgList = orgInfoMapper.selectList(new QueryWrapper<OrgInfo>()
                .eq("status", SysConf.VALID_STATUS)
                .eq("is_delete", 0)
                .gt("id", 0L)
                .orderByAsc("id"));
        if (orgList == null || orgList.isEmpty()) {
            return Collections.emptyList();
        }
        return orgList.stream().map(org -> {
            OrgInfoVo vo = new OrgInfoVo();
            vo.setId(org.getId());
            vo.setOrgName(org.getOrgName());
            vo.setOrgShortName(org.getOrgShortName());
            vo.setOrgCode(org.getOrgCode());
            return vo;
        }).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean register(UserRegisterReq req) {
        if (req == null) {
            throw new SystemException(ResultEnum.PARAM_ERROR, "注册参数不能为空");
        }
        verifyCaptcha(req);
        String orgMode = validateAndResolveOrgMode(req);
        validateRegisterOrg(req, orgMode);

        String cleanMobile = req.getMobile().trim();
        Map<String, Object> uniqueMap = new LinkedHashMap<>();
        uniqueMap.put(SysConf.MOBILE, cleanMobile);
        uniqueMap.put(SysConf.USERNAME, cleanMobile);
        judgeField(uniqueMap, null);

        String cleanPassword = req.getPassword().trim();
        String cleanNickName = StringUtils.isNotBlank(req.getNickName()) ? req.getNickName().trim() : cleanMobile;

        TUser tUser = new TUser();
        tUser.setUsername(cleanMobile);
        tUser.setMobile(cleanMobile);
        tUser.setNickName(cleanNickName);
        tUser.setStatus(SysConf.VALID_STATUS);
        tUser.setPassword(BCRYPT_ENCODER.encode(cleanPassword + cleanMobile));
        tUserMapper.insert(tUser);

        bindRegisterOrgAndRoles(tUser.getId(), orgMode, req);

        if (tUser.getId() != null) {
            permissionContextCacheService.invalidate(tUser.getId());
        }
        log.info("手机号注册成功: mobile={}, orgMode={}, userId={}", cleanMobile, orgMode, tUser.getId());
        return Boolean.TRUE;
    }

    private void verifyCaptcha(UserRegisterReq req) {
        if (StringUtils.isBlank(req.getCaptchaId()) || StringUtils.isBlank(req.getCaptchaCode())) {
            throw new SystemException(ResultEnum.PARAM_ERROR, "请输入图形验证码");
        }
        String captchaId = req.getCaptchaId().trim();
        String expectedCaptcha = redisUtils.get(LoginKey.loginCaptcha, captchaId);
        // 验证码单次消费，读取后立即删除防重放
        redisUtils.delete(LoginKey.loginCaptcha, captchaId);
        if (StringUtils.isBlank(expectedCaptcha) || !expectedCaptcha.equalsIgnoreCase(req.getCaptchaCode().trim())) {
            throw new SystemException(ResultEnum.PARAM_ERROR, "图形验证码错误或已过期");
        }
    }

    private String validateAndResolveOrgMode(UserRegisterReq req) {
        if (StringUtils.isBlank(req.getMobile()) || !req.getMobile().trim().matches(MOBILE_REGEX)) {
            throw new SystemException(ResultEnum.PARAM_ERROR, "请输入正确的11位手机号");
        }
        if (StringUtils.isBlank(req.getPassword()) || req.getPassword().trim().length() < 6) {
            throw new SystemException(ResultEnum.PARAM_ERROR, "密码长度不能少于6位");
        }
        String orgMode = StringUtils.isBlank(req.getOrgMode()) ? "" : req.getOrgMode().trim().toUpperCase(Locale.ROOT);
        if (!"CREATE".equals(orgMode) && !"JOIN".equals(orgMode)) {
            throw new SystemException(ResultEnum.PARAM_ERROR, "请选择机构入驻方式");
        }
        return orgMode;
    }

    private void validateRegisterOrg(UserRegisterReq req, String orgMode) {
        if ("CREATE".equals(orgMode)) {
            String orgName = req.getOrgName() == null ? "" : req.getOrgName().trim();
            if (orgName.length() < 2 || orgName.length() > 32) {
                throw new SystemException(ResultEnum.PARAM_ERROR, "机构名称长度需在2~32个字符之间");
            }
            return;
        }
        if (req.getTargetOrgId() == null) {
            throw new SystemException(ResultEnum.PARAM_ERROR, "请选择要申请加入的机构");
        }
        if (orgInfoMapper != null) {
            OrgInfo targetOrg = orgInfoMapper.selectById(req.getTargetOrgId());
            if (targetOrg == null
                    || (targetOrg.getIsDelete() != null && targetOrg.getIsDelete() != 0)
                    || !SysConf.VALID_STATUS.equals(targetOrg.getStatus())) {
                throw new SystemException(ResultEnum.PARAM_ERROR, "所选目标机构不存在或已停用");
            }
        }
    }

    private void bindRegisterOrgAndRoles(Long userId, String orgMode, UserRegisterReq req) {
        if ("CREATE".equals(orgMode)) {
            String cleanOrgName = req.getOrgName().trim();
            OrgInfo orgInfo = new OrgInfo();
            orgInfo.setOrgCode("org_" + System.currentTimeMillis() + "_" + ThreadLocalRandom.current().nextInt(1000, 9999));
            orgInfo.setOrgName(cleanOrgName);
            orgInfo.setOrgShortName(cleanOrgName.length() > 16 ? cleanOrgName.substring(0, 16) : cleanOrgName);
            orgInfo.setParentId(0L);
            orgInfo.setStatus(SysConf.VALID_STATUS);
            orgInfo.setSummary("手机号自助注册创建机构");
            if (orgInfoMapper != null) {
                orgInfoMapper.insert(orgInfo);
            }
            orgUserInfoService.assignSingleOrg(userId, orgInfo.getId());
            roleUserInfoService.assignRoles(userId,
                    resolveRoleIdsByCodes(List.of(RbacRoleCodes.GIFT_ADMIN, RbacRoleCodes.FAMILY_ADMIN)));
        } else {
            orgUserInfoService.submitOrgApplication(userId, req.getTargetOrgId());
            roleUserInfoService.assignRoles(userId,
                    resolveRoleIdsByCodes(List.of(RbacRoleCodes.GIFT_USER, RbacRoleCodes.FINANCE_USER)));
        }
    }

    private List<Long> resolveRoleIdsByCodes(List<String> roleCodes) {
        List<RoleInfo> roles = roleInfoMapper.selectList(Wrappers.<RoleInfo>lambdaQuery()
                .in(RoleInfo::getRoleCode, roleCodes)
                .eq(RoleInfo::getStatus, SysConf.VALID_STATUS)
                .eq(RoleInfo::getIsDelete, 0));
        List<Long> roleIds = roles == null ? Collections.emptyList()
                : roles.stream()
                        .map(RoleInfo::getId)
                        .filter(Objects::nonNull)
                        .toList();
        if (roleIds.isEmpty()) {
            throw new SystemException(ResultEnum.SYSTEM_ERROR, "系统默认注册角色配置缺失");
        }
        return roleIds;
    }

    @Override
    public Map<String, Object> login(HttpServletRequest request, String username, String password, Boolean isRemember) {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start("1.参数校验与Redis检查");
        if (StringUtils.isEmpty(username) || StringUtils.isEmpty(password)) {
            throw new UserException(ResultEnum.USER_USERNAME_OR_PASSWORD_EMPTY);
        }
        String ip = IpUtils.getIpAddr(request);

        // 并行从远端 Redis 异步读取校验限制次数与登录信息，消减公网网络 RTT 延迟开销
        final String finalIp = ip;
        CompletableFuture<String> limitCountFuture = CompletableFuture.supplyAsync(
                () -> redisUtils.get(LoginKey.loginLimitCount.getPrefix() + RedisConstants.SEGMENTATION + finalIp
                        + RedisConstants.SEGMENTATION + username),
                asyncTaskExecutor);

        CompletableFuture<TUserVo> redisUserFuture = CompletableFuture.supplyAsync(
                () -> redisUtils.get(LoginKey.loginAdmin, finalIp + RedisConstants.SEGMENTATION + username,
                        TUserVo.class),
                asyncTaskExecutor);

        String limitCount;
        TUserVo redisUser;
        try {
            CompletableFuture.allOf(limitCountFuture, redisUserFuture).join();
            limitCount = limitCountFuture.join();
            redisUser = redisUserFuture.join();
        } catch (CompletionException e) {
            log.error("并行读取 Redis 校验数据异常", e);
            throw new UserException(ResultEnum.SYSTEM_ERROR.getCode(), "并行读取登录校验数据失败");
        }

        Map<String, Object> result = new HashMap<>();
        // 如果登录错误超过限制，抛出异常
        if (limitCount != null && !limitCount.isBlank()
                && Integer.parseInt(limitCount) >= MAX_LOGIN_RETRY_LIMIT) {
            throw new UserException(ResultEnum.USER_LOGIN_ERROR_MORE);
        }
        // 检查 Redis 是否命中，并验证 Token。注意由于 headers 参数不在 CompletableFuture
        // 闭包内，我们可直接在主线程安全使用它
        String headers = request.getHeader(audience.getTokenHeader());
        if (redisUser != null && StringUtils.isNotBlank(headers) && authToken(headers)) {
            // 更新 token过期时间
            long expiration = isRemember != null && isRemember ? audience.getIsRememberMeExpiresSecond()
                    : audience.getExpiresSecond();
            refreshLoginPermissionContext(redisUser);

            // headers 为 uuidToken，先取出其对应的 barToken(jwt)
            String barToken = redisUtils.get(LoginKey.loginUuid, headers, String.class);
            if (StringUtils.isBlank(barToken)) {
                // 缺少映射时无法安全复用，进入正常登录流程重新签发
                log.warn("检测到缺失 loginUuid 映射，降级为重新登录流程，username:{}", username);
            } else {
                final String finalBarToken = barToken;
                final TUserVo finalRedisUser = redisUser;
                final String finalLoginIp = ip;

                // 并行异步更新三大 Token 映射的过期时间，消减多段网络 RTT 的累积延迟
                CompletableFuture<Void> updateAdminFuture = CompletableFuture.runAsync(
                        () -> redisUtils.setEx(LoginKey.loginAdmin,
                                finalLoginIp + RedisConstants.SEGMENTATION + username,
                                JSON.toJSONString(finalRedisUser,
                                        SerializerFeature.DisableCircularReferenceDetect),
                                expiration, TimeUnit.SECONDS),
                        asyncTaskExecutor);

                CompletableFuture<Void> updateUuidFuture = CompletableFuture.runAsync(
                        () -> redisUtils.setEx(LoginKey.loginUuid, headers, finalBarToken, expiration,
                                TimeUnit.SECONDS),
                        asyncTaskExecutor);

                CompletableFuture<Void> updateTokenFuture = CompletableFuture.runAsync(
                        () -> redisUtils.setEx(LoginKey.loginToken, finalBarToken,
                                JSON.toJSONString(finalRedisUser,
                                        SerializerFeature.DisableCircularReferenceDetect),
                                expiration, TimeUnit.SECONDS),
                        asyncTaskExecutor);

                CompletableFuture.allOf(updateAdminFuture, updateUuidFuture, updateTokenFuture).join();

                log.info("用户 {} 已登录，更新token过期时间，新过期时间：{} 秒", username, expiration);
                String refreshToken = issueRefreshToken(redisUser.getId(), username, Boolean.TRUE.equals(isRemember), headers);
                result.put(SysConf.TOKEN, headers);
                result.put(REFRESH_TOKEN_FIELD, refreshToken);
                result.put(SysConf.ADMIN, redisUser);
                return result;
            }
        }
        stopWatch.stop();

        stopWatch.start("2.数据库查询用户");
        TUser admin;

        // 1. 优先使用 username 精确查询（此字段拥有索引 user_uesrname_index 与
        // t_username_status_IDX，查询极其高效）
        LambdaQueryWrapper<TUser> queryByUsername = Wrappers.<TUser>lambdaQuery()
                .eq(TUser::getStatus, EStatus.ENABLE.getCode())
                .eq(TUser::getUsername, username)
                .last(SysConf.LIMIT_ONE);
        admin = this.getOne(queryByUsername);

        // 2. 如果未查到，且输入包含 '@' 符号，通常为邮箱登录，使用 email 查询
        if (admin == null && username.contains("@")) {
            LambdaQueryWrapper<TUser> queryByEmail = Wrappers.<TUser>lambdaQuery()
                    .eq(TUser::getStatus, EStatus.ENABLE.getCode())
                    .eq(TUser::getEmail, username)
                    .last(SysConf.LIMIT_ONE);
            admin = this.getOne(queryByEmail);
        }

        // 3. 如果未查到，且输入为 11 位纯数字，通常为手机号登录，使用 mobile 查询
        if (admin == null && username.length() == 11 && username.matches("\\d+")) {
            LambdaQueryWrapper<TUser> queryByMobile = Wrappers.<TUser>lambdaQuery()
                    .eq(TUser::getStatus, EStatus.ENABLE.getCode())
                    .eq(TUser::getMobile, username)
                    .last(SysConf.LIMIT_ONE);
            admin = this.getOne(queryByMobile);
        }

        // 4. 兜底策略：如果是其它不合常规的输入，使用原来的 union/or 条件进行模糊/全面匹配
        if (admin == null) {
            LambdaQueryWrapper<TUser> fallbackQuery = Wrappers.<TUser>lambdaQuery()
                    .eq(TUser::getStatus, EStatus.ENABLE.getCode())
                    .last(SysConf.LIMIT_ONE);
            fallbackQuery.and(qr -> qr.eq(TUser::getEmail, username).or().eq(TUser::getMobile, username).or()
                    .eq(TUser::getUsername, username));
            admin = this.getOne(fallbackQuery);
        }

        if (admin == null) {
            // 设置错误登录次数
            throw new UserException(ResultEnum.USER_LOGIN_ERROR_MORE.getCode(),
                    String.format(MessageConf.LOGIN_ERROR, setLoginCommit(request, username)));
        }
        stopWatch.stop();

        stopWatch.start("3.BCrypt密码校验");
        // 对密码进行加盐加密验证，采用SHA-256 + 随机盐【动态加盐】 + 密钥对密码进行加密
        boolean isPassword = BCRYPT_ENCODER.matches(password + admin.getUsername(), admin.getPassword());
        if (!isPassword) {
            // 密码错误，返回提示信息
            throw new UserException(ResultEnum.USER_LOGIN_ERROR_MORE.getCode(),
                    String.format(MessageConf.LOGIN_ERROR, setLoginCommit(request, username)));
        }
        stopWatch.stop();

        stopWatch.start("4.保存登录日志与JWT签发");
        String uuid = StringUtils.getUUID();
        result.put(SysConf.TOKEN, uuid);
        // 保存登录信息
        TUserLogin userLogin = saveLoginLog(request, admin, uuid, ip, isRemember);
        // 不返回密码到前端
        TUserVo tUserVo = new TUserVo();
        BeanUtils.copyProperties(admin, tUserVo, "password");
        // 在维护一张表，用于 uuid - token 互相转换
        long expiration = isRemember != null && isRemember ? audience.getIsRememberMeExpiresSecond() : audience.getExpiresSecond();
        redisUtils.setEx(LoginKey.loginUuid, userLogin.getTokenId(), userLogin.getToken(), expiration,
                TimeUnit.SECONDS);
        stopWatch.stop();

        stopWatch.start("5.异步获取头像");
        // 获取机构信息
        final TUser finalAdmin = admin;
        CompletableFuture<Void> avatarFuture = CompletableFuture.runAsync(() -> {
            if (finalAdmin.getAvatar() != null) {
                setAvatarUrls(tUserVo);
            }
        }, asyncTaskExecutor).exceptionally(ex -> {
            log.error("异步获取头像信息发生错误", ex);
            return null;
        });
        stopWatch.stop();

        stopWatch.start("6.构建权限上下文(buildContext)");
        // Login slim: org/roles/codes only — menus loaded later via GET /user/menus
        UserPermissionContextVo permissionContext = userPermissionContextService.buildContext(tUserVo.getId(), false);
        stopWatch.stop();

        stopWatch.start("7.装配权限与同步头像");
        completeLoginResponse(tUserVo, avatarFuture, permissionContext);
        stopWatch.stop();

        stopWatch.start("8.Redis缓存写入");
        try {
            ObjectMapper mapper = objectMapper.getIfAvailable();
            if (mapper == null) {
                throw new IllegalStateException("ObjectMapper bean is not available");
            }
            String userJson = mapper.writeValueAsString(tUserVo);
            final String finalUserJson = userJson;
            final String finalWriteIp = ip;

            // 并行异步写入远程 Redis 节点，将两次串行写网络 RTT 及带宽限制时间缩短一半
            CompletableFuture<Void> writeAdminFuture = CompletableFuture.runAsync(
                    () -> redisUtils.setEx(LoginKey.loginAdmin, finalWriteIp + RedisConstants.SEGMENTATION + username,
                            finalUserJson, expiration, TimeUnit.SECONDS),
                    asyncTaskExecutor);

            CompletableFuture<Void> writeTokenFuture = CompletableFuture.runAsync(
                    () -> redisUtils.setEx(LoginKey.loginToken, userLogin.getToken(), finalUserJson, expiration,
                            TimeUnit.SECONDS),
                    asyncTaskExecutor);

            CompletableFuture.allOf(writeAdminFuture, writeTokenFuture).join();
        } catch (Exception e) {
            log.error("并行写入用户 Redis 缓存失败", e);
            // 降级使用 FastJSON
            String userJson = JSON.toJSONString(tUserVo, SerializerFeature.DisableCircularReferenceDetect);
            redisUtils.setEx(LoginKey.loginAdmin, ip + RedisConstants.SEGMENTATION + username, userJson, expiration,
                    TimeUnit.SECONDS);
            redisUtils.setEx(LoginKey.loginToken, userLogin.getToken(), userJson, expiration, TimeUnit.SECONDS);
        }
        stopWatch.stop();

        String refreshToken = issueRefreshToken(admin.getId(), admin.getUsername(), Boolean.TRUE.equals(isRemember), uuid);
        result.put(REFRESH_TOKEN_FIELD, refreshToken);
        result.put(SysConf.ADMIN, tUserVo);
        log.info("登录成功，耗时：\n{}, {} 秒", formatStopWatchInSeconds(stopWatch),
                formatNanosToSeconds(stopWatch.getTotalTimeNanos()));
        return result;
    }

    private static String formatStopWatchInSeconds(StopWatch stopWatch) {
        StringBuilder sb = new StringBuilder();
        sb.append("StopWatch '").append(stopWatch.getId()).append("': running time = ")
                .append(formatNanosToSeconds(stopWatch.getTotalTimeNanos())).append(" s");
        if (stopWatch.getTaskCount() > 0) {
            sb.append('\n');
            sb.append("---------------------------------------------\n");
            sb.append("s          %     Task name\n");
            sb.append("---------------------------------------------\n");
            long totalNanos = stopWatch.getTotalTimeNanos();
            for (StopWatch.TaskInfo task : stopWatch.getTaskInfo()) {
                long taskNanos = task.getTimeNanos();
                int percent = totalNanos > 0 ? (int) Math.round(100.0 * taskNanos / totalNanos) : 0;
                sb.append(String.format("%11s", formatNanosToSeconds(taskNanos)))
                        .append("  ")
                        .append(String.format("%03d", percent))
                        .append("%  ")
                        .append(task.getTaskName())
                        .append('\n');
            }
        }
        return sb.toString();
    }

    private static String formatNanosToSeconds(long nanos) {
        long seconds = nanos / 1_000_000_000L;
        long remainder = nanos % 1_000_000_000L;
        if (seconds == 0) {
            return String.format("0.%09d", remainder);
        }
        return String.format("%d.%09d", seconds, remainder);
    }

    public TUserVo refreshLoginPermissionContext(TUserVo userVo) {
        if (userVo == null || userVo.getId() == null) {
            return userVo;
        }
        applyPermissionContext(userVo, userPermissionContextService.buildContext(userVo.getId(), false));
        return userVo;
    }

    @Override
    public List<MenuInfoVo> listCurrentUserMenus() {
        TUserVo loginUser = userUtils.getLoginUser();
        if (loginUser == null || loginUser.getId() == null) {
            throw new UserException(ResultEnum.USER_GET_INFO_ERROR);
        }
        return userPermissionContextService.listVisibleMenus(loginUser.getId());
    }

    public static void completeLoginResponse(TUserVo userVo, CompletableFuture<Void> avatarFuture,
            UserPermissionContextVo permissionContext) {
        if (avatarFuture != null) {
            try {
                avatarFuture.get(600, TimeUnit.MILLISECONDS);
            } catch (Exception e) {
                log.warn("登录异步获取头像超时或异常，安全降级继续登录主流程: {}", e.getMessage());
            }
        }
        applyPermissionContext(userVo, permissionContext);
    }

    public static void applyPermissionContext(TUserVo userVo, UserPermissionContextVo context) {
        if (userVo == null || context == null) {
            return;
        }
        userVo.setPermissionContext(context);
    }

    private TUserLogin saveLoginLog(HttpServletRequest request, TUser admin, String uuid, String ip,
            Boolean isRemember) {
        String roleName = "";
        long expiration = isRemember != null && isRemember ? audience.getIsRememberMeExpiresSecond() : audience.getExpiresSecond();
        String jwtToken = jwtTokenUtils.createJwt(admin.getUsername(), admin.getId(), roleName, audience.getClientId(),
                audience.getName(), expiration * 1000, audience.getBase64Secret());
        Map<String, String> map = new HashMap<>();
        String location = null;
        try {
            map = IpUtils.getOsAndBrowserInfo(request);
            location = IpUtils.getCityInfo(ip);
            log.info("ip:{},地址：{}", ip, location);
        } catch (Exception e) {
            log.error("获取ip地址和设备信息失败：{}", e.getMessage());
        }
        String token = audience.getTokenHead() + jwtToken;
        String os = map != null ? map.get(SysConf.OS) : "Unknown";
        String browser = map != null ? map.get(SysConf.BROWSER) : "Unknown";
        TUserLogin userLogin = TUserLogin.builder()
                .userId(admin.getId())
                .username(admin.getUsername())
                .nickName(admin.getNickName())
                .lastLoginTime(DateUtils.now())
                .tokenId(uuid)
                .token(token)
                .os(os)
                .broswer(browser)
                .loginIp(ip)
                .loginLocation(location)
                .build();
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        asyncTaskExecutor.execute(() -> {
            try {
                RequestContextHolder.setRequestAttributes(attributes);
                userLogin.insert();
            } catch (Exception e) {
                log.error("异步保存登录日志失败：{}", e.getMessage());
            } finally {
                RequestContextHolder.resetRequestAttributes();
            }
        });
        // 异步添加在线用户到 redis中
        onlineUserService.addOnlineUserAsync(userLogin, expiration);
        // 设置认证信息到 SecurityContextHolder
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(userLogin,
                userLogin, new ArrayList<>());
        authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authenticationToken);
        return userLogin;
    }

    /**
     * param request
     * param username 登录名称
     * description: 设置登录限制，返回剩余次数
     * author: alex
     * return: java.lang.Integer
     */
    private Integer setLoginCommit(HttpServletRequest request, String username) {
        String ip = IpUtils.getIpAddr(request);
        String loginCountKey = LoginKey.loginLimitCount.getPrefix() + RedisConstants.SEGMENTATION + ip +
                RedisConstants.SEGMENTATION + username;
        String count = redisUtils.get(loginCountKey);
        int surplusCount = MAX_LOGIN_RETRY_LIMIT;
        int exTime = 30;
        if (StringUtils.isNotEmpty(count)) {
            int curCount = Integer.parseInt(count) + 1;
            surplusCount -= curCount;
            redisUtils.setEx(loginCountKey, Integer.toString(curCount), exTime, TimeUnit.MINUTES);
        } else {
            surplusCount -= 1;
            redisUtils.setEx(loginCountKey, "1", exTime, TimeUnit.MINUTES);
        }
        return surplusCount;
    }

    @Override
    public List<TUserVo> getList(TUserVo tUserVo) {
        List<TUserVo> records = tUserMapper.getList(tUserVo);
        if (records == null || records.isEmpty()) {
            return records;
        }
        setAvatarUrls(records);
        return records;
    }

    public TUserVo getUserInfo(TUserVo tUserVo) {
        TUserVo userInfo = tUserMapper.getUserInfo(tUserVo);
        if (userInfo == null || userInfo.getAvatar() == null) {
            return userInfo;
        }
        setAvatarUrls(userInfo);
        return userInfo;
    }

    @Override
    public TUserVo getUserByUsername(String username) {
        TUserVo tUserVo = new TUserVo();
        tUserVo.setUsername(username);
        return getUserInfo(tUserVo);
    }

    @Override
    public Result<Boolean> logout(HttpServletRequest request) {
        String uuidToken = request.getHeader(audience.getTokenHeader());
        if (StringUtils.isEmpty(uuidToken) || "undefined".equalsIgnoreCase(uuidToken)
                || "null".equalsIgnoreCase(uuidToken)) {
            return Result.error(ResultEnum.PARAM_ERROR);
        } else {
            // 获取在线用户信息
            String barToken = redisUtils.get(LoginKey.loginUuid, uuidToken);
            redisUtils.delete(LoginKey.loginUuid, uuidToken);
            // 移除Redis 中的用户
            if (StringUtils.isNotEmpty(barToken)) {
                redisUtils.delete(LoginKey.loginToken, barToken);
            }
            redisUtils.delete(LoginKey.loginOnlineUser, uuidToken);
            String refreshToken = request.getParameter(REFRESH_TOKEN_FIELD);
            if (StringUtils.isBlank(refreshToken)) {
                refreshToken = request.getHeader("X-Refresh-Token");
            }
            if (StringUtils.isNotBlank(refreshToken)) {
                redisUtils.delete(LoginKey.loginRefreshToken, refreshToken);
            }
            SecurityContextHolder.clearContext();
            return Result.success();
        }
    }

    /**
     * param userLogin
     * param expiration
     * description: 添加在线用户
     * author: alex
     * return: void
     */
    @Override
    public void addOnLineAdmin(TUserLogin userLogin, long expiration) {
        OnlineAdmin onlineAdmin = OnlineAdmin.builder()
                .userId(userLogin.getUserId())
                .tokenId(userLogin.getTokenId())
                .token(userLogin.getToken())
                .os(userLogin.getOs())
                .browser(userLogin.getBroswer())
                .ipaddr(userLogin.getLoginIp())
                .loginLocation(userLogin.getLoginLocation())
                .loginTime(DateUtils.getTimeStr(userLogin.getLastLoginTime()))
                .roleName(null)
                .username(userLogin.getUsername())
                .expireTime(
                        DateUtils.getTimeStr(DateUtils.addTime(DateUtils.now(), expiration, ChronoUnit.SECONDS)))
                .build();
        // 从 Redis中获取IP来源
        String jsonResult = redisUtils.get(LoginKey.loginIpSource, userLogin.getLoginIp());
        if (StringUtils.isEmpty(jsonResult)) {
            try {
                String addresses = IpUtils.getAddresses(SysConf.IP + "=" + userLogin.getLoginIp());
                if (StringUtils.isNotEmpty(addresses)) {
                    onlineAdmin.setLoginLocation(addresses);
                    redisUtils.setEx(LoginKey.loginIpSource, userLogin.getLoginIp(), addresses, expiration * 24,
                            TimeUnit.SECONDS);
                }
            } catch (Exception e) {
                log.warn("根据 IP 解析地理位置异常: ip={}, error={}", userLogin.getLoginIp(), e.getMessage());
            }
        } else {
            onlineAdmin.setLoginLocation(jsonResult);
        }
    }

    private void judgeField(Map<String, Object> map, Long id) {
        if (map.isEmpty()) {
            return;
        }
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            String type = entry.getKey();
            long count = judgeValueCount(type, entry.getValue(), id);
            if (count > 0) {
                switch (type) {
                    case "username":
                        throw new UserException(ResultEnum.USER_USERNAME_EXISTS);
                    case "mobile":
                        throw new UserException(ResultEnum.USER_MOBILE_EXISTS);
                    case "email":
                        throw new UserException(ResultEnum.USER_EMAIL_EXISTS);
                    default:
                        throw new UserException(ResultEnum.PARAM_ERROR);
                }
            }
        }
    }

    /**
     * param type
     * param value
     * param id
     * description: 判断字段对应的值在数据库中的数量
     * author: alex
     * return: boolean
     */
    private long judgeValueCount(String type, Object value, Long id) {
        if (StringUtils.isEmpty(type)) {
            return 0;
        }
        QueryWrapper<TUser> query = new QueryWrapper<TUser>().eq("is_delete", 0);
        if (id != null) {
            query.ne("id", id);
        }
        switch (type) {
            case "username":
                query.eq("username", value);
                break;
            case "mobile":
                query.eq("mobile", value);
                break;
            case "email":
                query.eq("email", value);
                break;
            default:
                throw new UserException("400", "请输入正确的字段");
        }
        Long count = tUserMapper.selectCount(query);
        return count == null ? 0L : count;
    }

    private void setAvatarUrls(TUserVo userVo) {
        if (userVo == null || userVo.getAvatar() == null) {
            return;
        }
        try {
            Result<List<FileInfoVo>> fileInfo = ossApi.getFileInfo(Lists.newArrayList(userVo.getAvatar()), true);
            if (fileInfo != null && SysConf.RESULT_SUCCESS.equals(fileInfo.getCode()) && fileInfo.getData() != null
                    && !fileInfo.getData().isEmpty()) {
                FileInfoVo vo = fileInfo.getData().get(0);
                userVo.setAvatarUrl(vo.getPreUrl());
                userVo.setAvatarThumbnailUrl(vo.getPreThumbnailUrl());
            }
        } catch (Exception e) {
            log.error("获取头像文件错误：{}", e.getMessage());
        }
    }

    private void setAvatarUrls(Collection<TUserVo> records) {
        if (records == null || records.isEmpty()) {
            return;
        }
        List<Long> fileIdList = records.parallelStream()
                .map(TUserVo::getAvatar)
                .filter(Objects::nonNull)
                .toList();
        if (fileIdList.isEmpty()) {
            return;
        }
        try {
            Result<List<FileInfoVo>> result = ossApi.getFileInfo(fileIdList, true);
            if (result != null && SysConf.RESULT_SUCCESS.equals(result.getCode()) && result.getData() != null
                    && !result.getData().isEmpty()) {
                Map<Long, List<FileInfoVo>> fileMap = result.getData()
                        .parallelStream()
                        .collect(Collectors.groupingBy(FileInfoVo::getId));
                records.forEach(item -> {
                    List<FileInfoVo> fileInfoVos = fileMap.get(item.getAvatar());
                    if (fileInfoVos != null && !fileInfoVos.isEmpty()) {
                        FileInfoVo fileInfoVo = fileInfoVos.get(0);
                        item.setAvatarUrl(fileInfoVo.getPreUrl());
                        item.setAvatarThumbnailUrl(fileInfoVo.getPreThumbnailUrl());
                    }
                });
            }
        } catch (Exception e) {
            log.error("批量获取用户头像失败！", e);
        }
    }

    @Override
    public Boolean authToken(String uuidToken) {
        if (StringUtils.isEmpty(uuidToken) || "undefined".equalsIgnoreCase(uuidToken)
                || "null".equalsIgnoreCase(uuidToken)) {
            return false;
        }
        String barToken = redisUtils.get(LoginKey.loginUuid, uuidToken);
        if (StringUtils.isEmpty(barToken) || !barToken.startsWith(audience.getTokenHead())) {
            return false;
        }
        // 私钥
        String base64Secret = audience.getBase64Secret();
        String token = barToken.substring(audience.getTokenHead().length());
        // 校验 token
        if (StringUtils.isEmpty(token) || jwtTokenUtils.isExpiration(token, base64Secret)) {
            return false;
        }
        // 异步刷新token，不阻塞主流程
        tokenRefreshService.refreshTokenAsync(token, base64Secret, uuidToken, barToken);
        // 获取在线的管理员信息
        String username = jwtTokenUtils.getUsername(token, base64Secret);
        SecurityContextHolder.getContext().getAuthentication();
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            // 优先从 Redis 缓存中获取已登录的用户 VO 组装 UserDetails
            TUserVo userVo = redisUtils.get(LoginKey.loginToken, barToken, TUserVo.class);
            if (userVo == null) {
                log.info("未从缓存 loginToken 中找到用户 {}, 降级为数据库查询", username);
                userVo = getUserByUsername(username);
            }
            // 通过用户名加载 SpringSecurity用户
            UserDetails userDetails = SecurityUserFactory.create(userVo);
            // 校验 Token的有效性
            if (jwtTokenUtils.validateToken(token, userDetails, base64Secret)) {
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());
                // 以后可以 security中取得SecurityUser信息
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }
        return true;
    }

    @Override
    public Map<String, Object> refreshToken(String refreshToken) {
        if (StringUtils.isBlank(refreshToken)) {
            throw UserException.notLogin();
        }
        String sessionJson = redisUtils.get(LoginKey.loginRefreshToken, refreshToken);
        if (StringUtils.isBlank(sessionJson)) {
            throw UserException.notLogin();
        }
        JSONObject session = JSON.parseObject(sessionJson);
        if (session == null || StringUtils.isBlank(session.getString(SESSION_USERNAME_FIELD))) {
            redisUtils.delete(LoginKey.loginRefreshToken, refreshToken);
            throw UserException.notLogin();
        }
        String username = session.getString(SESSION_USERNAME_FIELD);
        boolean isRemember = Boolean.TRUE.equals(session.getBoolean(SESSION_REMEMBER_FIELD));
        String oldUuidToken = session.getString(UUID_TOKEN_FIELD);

        TUserVo userVo = getUserByUsername(username);
        if (userVo == null || userVo.getId() == null || !EStatus.ENABLE.getCode().equals(userVo.getStatus())) {
            redisUtils.delete(LoginKey.loginRefreshToken, refreshToken);
            throw UserException.notLogin();
        }

        long expiration = isRemember && audience.getIsRememberMeExpiresSecond() != null
                ? audience.getIsRememberMeExpiresSecond()
                : audience.getExpiresSecond();
        String newUuidToken = StringUtils.getUUID();
        String jwtToken = jwtTokenUtils.createJwt(userVo.getUsername(), userVo.getId(), "", audience.getClientId(),
                audience.getName(), expiration * 1000, audience.getBase64Secret());
        String newBarToken = audience.getTokenHead() + jwtToken;

        applyPermissionContext(userVo, userPermissionContextService.buildContext(userVo.getId(), false));
        String userJson = JSON.toJSONString(userVo, SerializerFeature.DisableCircularReferenceDetect);
        redisUtils.setEx(LoginKey.loginUuid, newUuidToken, newBarToken, expiration, TimeUnit.SECONDS);
        redisUtils.setEx(LoginKey.loginToken, newBarToken, userJson, expiration, TimeUnit.SECONDS);

        if (StringUtils.isNotBlank(oldUuidToken)) {
            String oldBarToken = redisUtils.get(LoginKey.loginUuid, oldUuidToken);
            redisUtils.delete(LoginKey.loginUuid, oldUuidToken);
            if (StringUtils.isNotBlank(oldBarToken)) {
                redisUtils.delete(LoginKey.loginToken, oldBarToken);
            }
        }

        session.put(UUID_TOKEN_FIELD, newUuidToken);
        long refreshTtl = resolveRefreshTtlSeconds();
        redisUtils.setEx(LoginKey.loginRefreshToken, refreshToken, session.toJSONString(), refreshTtl, TimeUnit.SECONDS);

        Map<String, Object> result = new HashMap<>(2);
        result.put(SysConf.TOKEN, newUuidToken);
        result.put(REFRESH_TOKEN_FIELD, refreshToken);
        return result;
    }

    private String issueRefreshToken(Long userId, String username, boolean isRemember, String uuidToken) {
        String refreshToken = StringUtils.getUUID();
        JSONObject session = new JSONObject();
        session.put("userId", userId);
        session.put(SESSION_USERNAME_FIELD, username);
        session.put(SESSION_REMEMBER_FIELD, isRemember);
        session.put(UUID_TOKEN_FIELD, uuidToken);
        redisUtils.setEx(LoginKey.loginRefreshToken, refreshToken, session.toJSONString(),
                resolveRefreshTtlSeconds(), TimeUnit.SECONDS);
        return refreshToken;
    }

    private long resolveRefreshTtlSeconds() {
        return audience.getIsRememberMeExpiresSecond() != null
                ? audience.getIsRememberMeExpiresSecond()
                : DEFAULT_REFRESH_TTL_SECONDS;
    }

    @Override
    public AuthRequest getAuthRequest(String appName) {
        OAuthProperties props = this.oauthProperties != null ? this.oauthProperties : new OAuthProperties();
        return switch (appName) {
            case "wechat_mp" -> new AuthWeChatMpRequest(AuthConfig.builder()
                    .clientId(props.getWechat().getClientId())
                    .clientSecret(props.getWechat().getClientSecret())
                    .redirectUri(props.getWechat().getRedirectUri())
                    .build());
            case "baidu" -> new AuthBaiduRequest(AuthConfig.builder()
                    .clientId(props.getBaidu().getClientId())
                    .clientSecret(props.getBaidu().getClientSecret())
                    .redirectUri(props.getBaidu().getRedirectUri())
                    .scopes(Arrays.asList(
                            AuthBaiduScope.BASIC.getScope(),
                            AuthBaiduScope.SUPER_MSG.getScope(),
                            AuthBaiduScope.NETDISK.getScope()))
                    .build());
            default -> null;
        };
    }
}
