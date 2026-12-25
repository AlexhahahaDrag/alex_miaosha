package com.alex.api.finance.gift.person.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "GiftPersonSummaryVo", description = "gift person page summary")
public class GiftPersonSummaryVo {

    @Schema(description = "person count")
    private Long personCount = 0L;

    @Schema(description = "net amount")
    private BigDecimal netAmount = BigDecimal.ZERO;

    @Schema(description = "total receive amount")
    private BigDecimal totalReceiveAmount = BigDecimal.ZERO;

    @Schema(description = "total give amount")
    private BigDecimal totalGiveAmount = BigDecimal.ZERO;

    @Schema(description = "positive balance sum")
    private BigDecimal positiveBalanceSum = BigDecimal.ZERO;

    @Schema(description = "negative balance sum")
    private BigDecimal negativeBalanceSum = BigDecimal.ZERO;

    @Schema(description = "active count")
    private Long activeCount = 0L;

    @Schema(description = "pending maintenance count")
    private Long pendingMaintenanceCount = 0L;

    @Schema(description = "year total amount")
    private BigDecimal yearTotalAmount = BigDecimal.ZERO;

    @Schema(description = "pending return amount")
    private BigDecimal pendingReturnAmount = BigDecimal.ZERO;
}
