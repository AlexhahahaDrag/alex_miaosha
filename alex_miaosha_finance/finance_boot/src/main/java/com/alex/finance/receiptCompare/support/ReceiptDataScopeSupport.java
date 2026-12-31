package com.alex.finance.receiptCompare.support;

import com.alex.api.user.orgInfo.vo.OrgInfoVo;
import com.alex.api.user.orgUserInfo.api.OrgUserInfoApi;
import com.alex.api.user.orgUserInfo.vo.OrgUserInfoVo;
import com.alex.api.user.roleInfo.vo.RoleInfoVo;
import com.alex.api.user.userInfo.UserUtils;
import com.alex.api.user.userInfo.vo.TUserVo;
import com.alex.common.exception.UserException;
import com.alex.base.common.Result;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 小票比价模块数据权限支撑。
 * <p>
 * 与 {@code @DataPermission(field = "user_id")}（默认 USER_OWNER）保持一致：
 * 超管不限；机构管理员可见本机构成员的数据；普通用户仅可见本人数据。
 */
@Component
@RequiredArgsConstructor
public class ReceiptDataScopeSupport {

    private final UserUtils userUtils;
    private final OrgUserInfoApi orgUserInfoApi;

    public TUserVo requireLoginUser() {
        TUserVo user = userUtils.getLoginUser();
        if (user == null) {
            throw UserException.notLogin();
        }
        return user;
    }

    public Long loginUserId() {
        return requireLoginUser().getId();
    }

    public Long loginOrgId(TUserVo user) {
        OrgInfoVo orgInfoVo = user.getOrgInfoVo();
        return orgInfoVo != null ? orgInfoVo.getId() : user.getOrgId();
    }

    public boolean isSuper(TUserVo user) {
        return hasRoleContaining(user, "super");
    }

    public boolean isAdmin(TUserVo user) {
        return !isSuper(user) && hasRoleContaining(user, "admin");
    }

    /** 实体级访问断言：用于按 ID 查询/修改/删除前的归属校验。 */
    public void assertAccessible(Long entityUserId, Long entityOrgId, String resourceName) {
        if (entityUserId == null && entityOrgId == null) {
            throw UserException.forbidden(resourceName + "不存在或无权访问");
        }
        TUserVo user = requireLoginUser();
        if (isSuper(user)) {
            return;
        }
        if (user.getId().equals(entityUserId)) {
            return;
        }
        if (isAdmin(user)) {
            Long orgId = loginOrgId(user);
            if (orgId != null && resolveOrgMemberUserIds(orgId).contains(entityUserId)) {
                return;
            }
        }
        throw UserException.forbidden("无权访问其他用户的" + resourceName);
    }

    private List<Long> resolveOrgMemberUserIds(Long orgId) {
        OrgUserInfoVo query = new OrgUserInfoVo();
        query.setOrgId(String.valueOf(orgId));
        query.setStatus("1");
        Result<Page<OrgUserInfoVo>> result = orgUserInfoApi.getOrgUserInfoPage(1L, 500L, query);
        if (result == null || result.getData() == null || result.getData().getRecords() == null) {
            return List.of();
        }
        return result.getData().getRecords().stream()
                .map(OrgUserInfoVo::getUserId)
                .filter(StringUtils::hasText)
                .map(Long::valueOf)
                .distinct()
                .toList();
    }

    private boolean hasRoleContaining(TUserVo user, String keyword) {
        List<RoleInfoVo> roles = user.getRoleInfoVoList();
        if (roles == null) {
            return false;
        }
        return roles.stream()
                .filter(r -> r != null && r.getRoleCode() != null)
                .anyMatch(r -> r.getRoleCode().contains(keyword));
    }
}
