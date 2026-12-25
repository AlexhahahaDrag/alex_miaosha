package com.alex.api.finance.prepaidCardInfoT.vo;

import com.alex.common.common.BaseVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "PrepaidDashboardOverviewVo", description = "消费卡仪表盘总览数据")
public class PrepaidDashboardOverviewVo extends BaseVo<PrepaidDashboardOverviewVo> {

    @Schema(description = "总消费卡数量")
    private Integer totalCards;

    @Schema(description = "较上月卡数变化（新增-上月新增）")
    private Integer totalCardsMoM;

    @Schema(description = "总余额")
    private BigDecimal totalBalance;

    @Schema(description = "较上月总余额变化（本月净变动-上月净变动）")
    private BigDecimal totalBalanceMoM;

    @Schema(description = "本月消费（正值）")
    private BigDecimal monthExpense;

    @Schema(description = "本月消费较上月变化")
    private BigDecimal monthExpenseMoM;

    @Schema(description = "本月充值（正值）")
    private BigDecimal monthRecharge;

    @Schema(description = "本月充值较上月变化")
    private BigDecimal monthRechargeMoM;
}

