package com.alex.api.user.roleInfo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 角色分配机构请求体
 */
@Data
@Schema(name = "RoleOrgAssignRequest", description = "角色分配机构请求")
public class RoleOrgAssignRequest {

    @Schema(description = "角色id")
    private Long roleId;

    @Schema(description = "机构id列表")
    private List<Long> orgIds;
}
