package com.alex.api.user.roleInfo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 岗位角色权限 AI 推荐请求
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "RoleAiRecommendReq", description = "岗位角色权限 AI 推荐请求")
public class RoleAiRecommendReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "角色名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String roleName;

    @Schema(description = "角色编码")
    private String roleCode;

    @Schema(description = "角色职责描述/工作内容", requiredMode = Schema.RequiredMode.REQUIRED)
    private String description;
}
