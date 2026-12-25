package com.alex.api.user.userInfo.vo;

import com.alex.api.user.menuInfo.vo.MenuInfoVo;
import com.alex.api.user.orgInfo.vo.OrgInfoVo;
import com.alex.api.user.roleInfo.vo.RoleInfoVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Schema(name = "UserPermissionContextVo", description = "用户权限上下文Vo")
public class UserPermissionContextVo {

    @Schema(description = "机构信息")
    private OrgInfoVo orgInfo;

    @Schema(description = "角色列表")
    private List<RoleInfoVo> roleList;

    @Schema(description = "权限编码列表")
    private List<String> permissionCodes;

    @Schema(description = "按钮权限编码列表")
    private List<String> buttonPermissionCodes;

    @Schema(description = "菜单列表")
    private List<MenuInfoVo> menuList;

    @Schema(description = "是否超级管理员")
    private Boolean superAdmin;
}
