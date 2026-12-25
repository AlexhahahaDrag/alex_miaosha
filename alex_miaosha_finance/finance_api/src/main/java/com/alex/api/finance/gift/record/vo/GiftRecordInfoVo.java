package com.alex.api.finance.gift.record.vo;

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
@Schema(name = "GiftRecordInfoVo", description = "gift record vo")
public class GiftRecordInfoVo extends BaseVo<GiftRecordInfoVo> {

    @JsonSerialize(using = Long2StringSerializer.class)
    @Schema(description = "org id")
    private Long orgId;

    @JsonSerialize(using = Long2StringSerializer.class)
    @Schema(description = "user id")
    private Long userId;

    @JsonSerialize(using = Long2StringSerializer.class)
    @Schema(description = "event id")
    private Long eventId;

    @Schema(description = "event type code or custom label")
    private String eventType;

    @JsonSerialize(using = Long2StringSerializer.class)
    @Schema(description = "event type option id")
    private Long eventOptionId;

    @JsonSerialize(using = Long2StringSerializer.class)
    @Schema(description = "giver person id")
    private Long giverPersonId;

    @JsonSerialize(using = Long2StringSerializer.class)
    @Schema(description = "receiver person id")
    private Long receiverPersonId;

    @JsonSerialize(using = Long2StringSerializer.class)
    @Schema(description = "related source record id")
    private Long relatedRecordId;

    @Schema(description = "gift direction: GIVE/RECEIVE/RETURN")
    private String direction;

    @Schema(description = "amount")
    private BigDecimal amount;

    @Schema(description = "pay time")
    private LocalDateTime payTime;

    @Schema(description = "returned flag")
    private Integer returnedFlag;

    @Schema(description = "remark")
    private String remark;

    @Schema(description = "event name")
    private String eventName;

    @Schema(description = "giver person name")
    private String giverPersonName;

    @Schema(description = "receiver person name")
    private String receiverPersonName;

    @Schema(description = "display person name")
    private String personName;

    @Schema(description = "relation type")
    private String relationType;

    @Schema(description = "payment method")
    private String paymentMethod;

    @Schema(description = "handler name")
    private String handlerName;
}
