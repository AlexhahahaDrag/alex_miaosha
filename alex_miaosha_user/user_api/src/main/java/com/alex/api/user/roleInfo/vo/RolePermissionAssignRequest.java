package com.alex.api.user.roleInfo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 角色分配权限请求体
 */
@Data
@Schema(name = "RolePermissionAssignRequest", description = "角色分配权限请求")
public class RolePermissionAssignRequest {

    @Schema(description = "角色id")
    private Long roleId;

    @Schema(description = "权限id列表")
    private List<Long> permissionIds;
}
