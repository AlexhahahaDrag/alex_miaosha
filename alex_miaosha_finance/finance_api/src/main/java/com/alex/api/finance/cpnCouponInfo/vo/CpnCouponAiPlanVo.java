package com.alex.api.finance.cpnCouponInfo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 优惠券 AI 智能策划方案结果
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "CpnCouponAiPlanVo", description = "优惠券 AI 智能策划方案结果")
public class CpnCouponAiPlanVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "建议优惠券名称")
    private String couponName;

    @Schema(description = "建议单张面值(元)")
    private BigDecimal unitValue;

    @Schema(description = "建议最低使用门槛(元)")
    private BigDecimal minSpend;

    @Schema(description = "建议发行总量(张)")
    private Integer totalQuantity;

    @Schema(description = "建议有效期天数")
    private Integer validDays;

    @Schema(description = "折扣力度说明(如: 满100减20相当于8折)")
    private String discountRate;

    @Schema(description = "营销转化文案")
    private String marketingCopy;

    @Schema(description = "AI策略考量与预算核算说明")
    private String strategyReasoning;
}
