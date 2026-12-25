package com.alex.api.finance.gift.person.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "GiftPersonBusinessVo", description = "gift person aggregate row")
public class GiftPersonBusinessVo extends GiftPersonInfoVo {

    @Schema(description = "total give amount")
    private BigDecimal totalGiveAmount = BigDecimal.ZERO;

    @Schema(description = "total receive amount")
    private BigDecimal totalReceiveAmount = BigDecimal.ZERO;

    @Schema(description = "net amount")
    private BigDecimal netAmount = BigDecimal.ZERO;

    @Schema(description = "latest record time")
    private LocalDateTime latestRecordTime;

    @Schema(description = "latest event name")
    private String latestEventName;

    @Schema(description = "latest direction")
    private String latestDirection;

    @Schema(description = "pending return amount")
    private BigDecimal pendingReturnAmount = BigDecimal.ZERO;

    @Schema(description = "relation status: ACTIVE, GENERAL, DISTANT")
    private String relationStatus;
}
