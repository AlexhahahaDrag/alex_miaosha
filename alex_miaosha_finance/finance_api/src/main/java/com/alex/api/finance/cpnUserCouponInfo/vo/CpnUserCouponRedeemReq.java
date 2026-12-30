package com.alex.api.finance.cpnUserCouponInfo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @description:  用户消费券核销请求（按数量核销）
 * @author:       alex
 * @createDate:   2025-12-18
 * @version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "CpnUserCouponRedeemReq", description = "用户消费券核销请求（按数量核销）")
public class CpnUserCouponRedeemReq {

    @Schema(description = "核销用户ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "userId 不能为空") // 入参校验
    private Long userId;

    @Schema(description = "消费券ID（外键关联 cpn_coupon_info_t.id）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "couponId 不能为空") // 入参校验
    private Long couponId;

    @Schema(description = "消费券ID（外键关联 cpn_user_coupon_info_t.id）", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userCouponId;

    @Schema(description = "本次核销数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "redemptionQuantity 不能为空") // 入参校验
    private Integer redemptionQuantity;

    @Schema(description = "关联的订单ID")
    private Long orderId;

    @Schema(description = "核销商家ID")
    private Integer merchantId;

    @Schema(description = "核销券的面值（参考，可不传）")
    private BigDecimal redemptionValue;

    @Schema(description = "核销时间（不传默认取当前时间）")
    private LocalDateTime redemptionTime;

    @Schema(description = "备注")
    private String remarks;
}


