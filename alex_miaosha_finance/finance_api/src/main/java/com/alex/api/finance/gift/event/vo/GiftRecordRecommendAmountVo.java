package com.alex.api.finance.gift.event.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.List;

@Data
@Accessors(chain = true)
@Schema(name = "GiftRecordRecommendAmountVo", description = "金额智能推荐")
public class GiftRecordRecommendAmountVo {

    @Schema(description = "历史平均金额")
    private BigDecimal averageAmount;

    @Schema(description = "最近一次金额")
    private BigDecimal latestAmount;

    @Schema(description = "事由默认推荐金额")
    private BigDecimal defaultAmount;

    @Schema(description = "梯度推荐金额列表")
    private List<BigDecimal> recommendations;

    @Schema(description = "AI人情决策建议与理由（可选）")
    private String aiReasoning;

    @Schema(description = "智能礼仪贺词/温馨提示（可选）")
    private String aiGreetingTip;
}
