package com.alex.api.finance.gift.event.vo;

import com.alex.common.common.BaseVo;
import com.alex.common.config.Long2StringSerializer;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(name = "GiftEventInfoVo", description = "gift event vo")
public class GiftEventInfoVo extends BaseVo<GiftEventInfoVo> {

    @JsonSerialize(using = Long2StringSerializer.class)
    @Schema(description = "org id")
    private Long orgId;

    @JsonSerialize(using = Long2StringSerializer.class)
    @Schema(description = "user id")
    private Long userId;

    @Schema(description = "event name")
    private String eventName;

    @Schema(description = "event type")
    private String eventType;

    @JsonSerialize(using = Long2StringSerializer.class)
    @Schema(description = "event type option id")
    private Long eventTypeOptionId;

    @Schema(description = "event time")
    private LocalDateTime eventTime;

    @JsonSerialize(using = Long2StringSerializer.class)
    @Schema(description = "host person id")
    private Long hostPersonId;

    @Schema(description = "host person name")
    private String hostPersonName;

    @Schema(description = "participant count")
    private Long participantCount;

    @Schema(description = "total amount")
    private BigDecimal totalAmount;

    @Schema(description = "remark")
    private String remark;
}
