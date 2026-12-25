package com.alex.api.user.roleInfo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 角色分配用户请求体
 */
@Data
@Schema(name = "RoleUserAssignRequest", description = "角色分配用户请求")
public class RoleUserAssignRequest {

    @Schema(description = "角色id")
    private Long roleId;

    @Schema(description = "用户id列表")
    private List<Long> userIds;
}
