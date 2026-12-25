package com.alex.api.finance.gift.summary.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "GiftRelationDistributionVo", description = "gift relation distribution")
public class GiftRelationDistributionVo {

    private String relationType;

    private Long count = 0L;
}
