package com.alex.finance.cpnCouponInfo.entity;

import com.alex.common.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * @description:  消费券信息表类
 * @author:       alex
 * @createDate: 2025-12-17 17:54:42
 * @version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("cpn_coupon_info_t")
@Schema(name = "CpnCouponInfo对象", description = "消费券信息表")
public class CpnCouponInfo extends BaseEntity<CpnCouponInfo>{

    @Schema(description = "消费券名称")
    @TableField("coupon_name")
    private String couponName;

    @Schema(description = "消费券总发行数量")
    @TableField("total_quantity")
    private Integer totalQuantity;

    @Schema(description = "有效期开始时间")
    @TableField("start_date")
    private LocalDateTime startDate;

    @Schema(description = "有效期结束时间")
    @TableField("end_date")
    private LocalDateTime endDate;

    @Schema(description = "消费券单张面值")
    @TableField("unit_value")
    private BigDecimal unitValue;

    @Schema(description = "最低消费门槛")
    @TableField("min_spend")
    private BigDecimal minSpend;

    /**
     * AI Agent：支付状态
     * - 1：已支付
     * - 0：未支付
     */
    @Schema(description = "支付状态（1：已支付，0：未支付）")
    @TableField("payment_status")
    private Integer paymentStatus;

}
