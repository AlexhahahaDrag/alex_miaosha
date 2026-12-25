package com.alex.api.user.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 超级管理员工作台全景 KPI 与态势看板 VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "超级管理员工作台全景看板数据")
public class SuperAdminDashboardVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "全平台注册用户总量", example = "12480")
    private Long totalUsers;

    @Schema(description = "活跃组织机构/家庭总数", example = "86")
    private Long activeOrgs;

    @Schema(description = "全平台累计流转总额 (元)", example = "842600.00")
    private BigDecimal totalTurnover;

    @Schema(description = "微服务集群实时请求吞吐峰值 (QPS)", example = "3420")
    private Integer clusterQps;

    @Schema(description = "微服务集群各节点健康状态")
    private List<MicroServiceHealthVo> serviceNodes;

    @Schema(description = "近7天趋势横坐标日期列表", example = "[\"10-17\", \"10-18\", \"10-19\", \"10-20\", \"10-21\", \"10-22\", \"10-23\"]")
    private List<String> trendDates;

    @Schema(description = "近7天 QPS 吞吐走势", example = "[2100, 2400, 2800, 3100, 2900, 3300, 3420]")
    private List<Integer> trendQps;

    @Schema(description = "近7天业务记账与交易单量走势", example = "[120, 150, 180, 210, 190, 260, 280]")
    private List<Integer> trendOrders;
}
