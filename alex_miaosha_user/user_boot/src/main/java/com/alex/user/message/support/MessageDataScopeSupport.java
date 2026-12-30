package com.alex.user.message.support;

import com.alex.api.user.orgInfo.vo.OrgInfoVo;
import com.alex.api.user.roleInfo.vo.RoleInfoVo;
import com.alex.api.user.userInfo.UserUtils;
import com.alex.api.user.userInfo.vo.TUserVo;
import com.alex.common.exception.UserException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 系统消息中心统一数据权限支撑类（与 DataPermissionHandlerImpl 规则一致）
 */
@Component
@RequiredArgsConstructor
public class MessageDataScopeSupport {

    private final UserUtils userUtils;

    public TUserVo requireLoginUser() {
        TUserVo user = userUtils.getLoginUser();
        if (user == null) {
            throw UserException.notLogin();
        }
        return user;
    }

    public boolean isSuper(TUserVo user) {
        return hasRoleContaining(user, "super");
    }

    public Long loginOrgId(TUserVo user) {
        OrgInfoVo orgInfoVo = user.getOrgInfoVo();
        return orgInfoVo != null ? orgInfoVo.getId() : user.getOrgId();
    }

    private boolean hasRoleContaining(TUserVo user, String keyword) {
        if (user == null) {
            return false;
        }
        List<RoleInfoVo> roles = user.getRoleInfoVoList();
        if (roles == null) {
            return false;
        }
        return roles.stream()
                .filter(r -> r != null && r.getRoleCode() != null)
                .anyMatch(r -> r.getRoleCode().contains(keyword));
    }
}
