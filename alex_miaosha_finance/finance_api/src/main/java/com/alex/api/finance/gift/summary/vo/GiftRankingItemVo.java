package com.alex.api.finance.gift.summary.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "GiftRankingItemVo", description = "gift ranking item")
public class GiftRankingItemVo {

    private String name;

    private BigDecimal amount = BigDecimal.ZERO;

    private Long count = 0L;
}
