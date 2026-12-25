package com.alex.api.user.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 工作台系统审计与核心动态时间线 VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "工作台系统审计与核心动态时间线")
public class SystemAuditLogVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "事件唯一 ID", example = "evt-101")
    private String id;

    @Schema(description = "事件标题", example = "用户权限分配")
    private String title;

    @Schema(description = "详细描述", example = "为用户 majf 分配机构管理员角色")
    private String description;

    @Schema(description = "操作人", example = "super_super")
    private String operator;

    @Schema(description = "操作时间", example = "2026-10-23 15:30:00")
    private String operateTime;

    @Schema(description = "业务标签分类", example = "安全鉴权")
    private String tag;

    @Schema(description = "标签颜色", example = "purple")
    private String tagColor;
}
