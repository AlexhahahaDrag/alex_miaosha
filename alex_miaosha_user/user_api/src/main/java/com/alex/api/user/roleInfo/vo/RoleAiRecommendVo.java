package com.alex.api.user.roleInfo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * 岗位角色权限 AI 推荐响应
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "RoleAiRecommendVo", description = "岗位角色权限 AI 推荐响应")
public class RoleAiRecommendVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "推荐勾选的菜单ID列表(字符串类型)")
    private List<String> recommendedMenuIds;

    @Schema(description = "推荐勾选的菜单名称列表")
    private List<String> recommendedMenuNames;

    @Schema(description = "推荐按钮权限编码清单")
    private List<String> recommendedPermissionCodes;

    @Schema(description = "AI 岗位职责与权限匹配分析理由")
    private String reasoning;
}
