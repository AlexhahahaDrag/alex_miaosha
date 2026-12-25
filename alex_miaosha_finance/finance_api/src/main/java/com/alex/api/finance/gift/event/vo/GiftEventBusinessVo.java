package com.alex.api.finance.gift.event.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "GiftEventBusinessVo", description = "gift event aggregate row")
public class GiftEventBusinessVo extends GiftEventInfoVo {

    @Schema(description = "participant count")
    private Long participantCount = 0L;

    @Schema(description = "total amount")
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Schema(description = "receive amount")
    private BigDecimal receiveAmount = BigDecimal.ZERO;

    @Schema(description = "give amount")
    private BigDecimal giveAmount = BigDecimal.ZERO;

    @Schema(description = "event status")
    private String eventStatus;

    @Schema(description = "location text")
    private String locationText;
}
