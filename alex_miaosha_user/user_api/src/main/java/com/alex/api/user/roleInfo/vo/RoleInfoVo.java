package com.alex.api.user.roleInfo.vo;

import com.alex.api.user.permissionInfo.vo.PermissionInfoVo;
import com.alex.api.user.rolePermissionInfo.vo.RolePermissionInfoVo;
import com.alex.api.user.roleUserInfo.vo.RoleUserInfoVo;
import com.alex.common.common.BaseVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * description: 角色信息表Vo
 * author: majf
 * createDate: 2024-01-14 21:56:18
 * version: 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(name = "RoleInfoVo", description = "角色信息表Vo")
public class RoleInfoVo extends BaseVo<RoleInfoVo> {

    @Schema(description = "角色编码")
    private String roleCode;

    @Schema(description = "角色名称")
    private String roleName;

    @Schema(description = "描述")
    private String summary;

    @Schema(description = "状态,字典(is_valid) 1：有效,0:失效)")
    private String status;

    @Schema(description = "绑定用户数")
    private Long boundUserCount;

    @Schema(description = "权限数量")
    private Long permissionCount;

    @Schema(description = "权限列表")
    private List<PermissionInfoVo> permissionList;

    @Schema(description = "角色权限列表")
    private List<RolePermissionInfoVo> rolePermissionInfoVoList;

    @Schema(description = "角色用户列表")
    private List<RoleUserInfoVo> roleUserInfoVoList;

    @Schema(description = "绑定机构id列表（创建时可选；缺省则绑定登录用户有效机构）")
    private List<String> orgIds;

    @Schema(description = "绑定机构名称列表（逗号分隔）")
    private String orgNames;
}
