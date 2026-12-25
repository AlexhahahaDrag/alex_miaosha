package com.alex.api.finance.gift.summary.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "GiftReturnRecommendationVo", description = "AI 智能回礼档位测算响应")
public class GiftReturnRecommendationVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "亲友姓名")
    private String personName;

    @Schema(description = "关系类型名称")
    private String relationTypeName;

    @Schema(description = "历史互赠参考基准金额")
    private BigDecimal historicalBaseAmount = BigDecimal.ZERO;

    @Schema(description = "最低体面档金额 (底线守礼)")
    private BigDecimal minDecentAmount = BigDecimal.ZERO;

    @Schema(description = "推荐平衡档金额 (最体面合适)")
    private BigDecimal recommendedAmount = BigDecimal.ZERO;

    @Schema(description = "热络加码档金额 (深化情谊)")
    private BigDecimal generousAmount = BigDecimal.ZERO;

    @Schema(description = "民间吉利备选档位列表")
    private List<BigDecimal> auspiciousTierList;

    @Schema(description = "AI 测算推导依据与规则摘要")
    private String ruleSummary;

    @Schema(description = "随赠贺词与祝颂语锦囊")
    private String blessingWords;
}
