package com.alex.api.user.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 微服务集群节点健康与探针指标 VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "微服务集群节点健康与探针指标")
public class MicroServiceHealthVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "服务唯一标识", example = "alex-gateway")
    private String serviceId;

    @Schema(description = "微服务显示名称", example = "Spring Cloud 统一网关")
    private String name;

    @Schema(description = "微服务监听端口", example = "30001")
    private Integer port;

    @Schema(description = "核心职责描述", example = "路由转发、统一鉴权、分布式限流")
    private String desc;

    @Schema(description = "在线状态 (UP / DOWN / DEGRADED)", example = "UP")
    private String status;

    @Schema(description = "网络探测时延 (毫秒)", example = "15")
    private Long latency;

    @Schema(description = "最近探测时间", example = "2026-10-23 16:30:00")
    private String lastCheckTime;
}
