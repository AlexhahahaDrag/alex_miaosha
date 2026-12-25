package com.alex.api.finance.gift.summary.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "GiftAmountTrendVo", description = "gift amount trend")
public class GiftAmountTrendVo {

    // 标签
    private String label;

    // 支出总金额
    private BigDecimal giveAmount = BigDecimal.ZERO;

    // 收入总金额
    private BigDecimal receiveAmount = BigDecimal.ZERO;
}
