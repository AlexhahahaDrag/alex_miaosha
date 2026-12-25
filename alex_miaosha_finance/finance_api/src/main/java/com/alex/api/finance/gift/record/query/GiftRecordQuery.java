package com.alex.api.finance.gift.record.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "GiftRecordQuery", description = "gift record query")
public class GiftRecordQuery implements Serializable {

    @Schema(description = "keyword")
    private String keyword;

    @Schema(description = "event id")
    private Long eventId;

    @Schema(description = "giver person id")
    private Long giverPersonId;

    @Schema(description = "receiver person id")
    private Long receiverPersonId;

    @Schema(description = "direction")
    private String direction;

    @Schema(description = "return status")
    private String returnStatus;

    @Schema(description = "pay time start")
    private LocalDateTime payTimeStart;

    @Schema(description = "pay time end")
    private LocalDateTime payTimeEnd;

    @Schema(description = "amount min")
    private BigDecimal amountMin;

    @Schema(description = "amount max")
    private BigDecimal amountMax;
}
