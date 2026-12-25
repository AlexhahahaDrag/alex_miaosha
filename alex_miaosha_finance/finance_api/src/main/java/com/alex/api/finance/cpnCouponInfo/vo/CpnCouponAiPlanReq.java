package com.alex.api.finance.cpnCouponInfo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 优惠券 AI 智能策划请求
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "CpnCouponAiPlanReq", description = "优惠券 AI 智能策划请求")
public class CpnCouponAiPlanReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "营销总预算(元)")
    private BigDecimal budget;

    @Schema(description = "营销核心目标(如: 拉新获客/提升客单价/沉睡促活/清库存)")
    private String targetGoal;

    @Schema(description = "适用行业/品类(如: 美食餐饮/数码美妆/日常百货)")
    private String industryCategory;

    @Schema(description = "期望触达/发放用户数")
    private Integer expectedUsers;
}
