package com.alex.api.finance.gift.event.query;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(name = "GiftEventQuery", description = "gift event query")
public class GiftEventQuery implements Serializable {

    @Schema(description = "keyword")
    private String keyword;

    @Schema(description = "event type")
    private String eventType;

    @Schema(description = "event status")
    private String eventStatus;

    @Schema(description = "event time start")
    private LocalDateTime eventTimeStart;

    @Schema(description = "event time end")
    private LocalDateTime eventTimeEnd;
}
