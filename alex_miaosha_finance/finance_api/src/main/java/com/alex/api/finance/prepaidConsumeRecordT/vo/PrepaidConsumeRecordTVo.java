package com.alex.api.finance.prepaidConsumeRecordT.vo;

import com.alex.common.common.BaseVo;
import com.alex.common.config.Long2StringSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * description:  消费卡交易记录表Vo
 * author:       alex
 * createDate:   2025-04-30 08:21:48
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "PrepaidConsumeRecordTVo", description = "消费卡交易记录表Vo")
public class PrepaidConsumeRecordTVo extends BaseVo<PrepaidConsumeRecordTVo>{

    @JsonSerialize(using = Long2StringSerializer.class)
    @Schema(description = "卡号（关联prepaid_card_info_t.card_id）")
    private Long cardId;

    @Schema(description = "卡名称")
    private String cardName;

    @Schema(description = "消费类型")
    private String type;

    @Schema(description = "交易流水号（业务唯一）")
    private String orderNo;

    @Schema(description = "交易金额（正消费，负充值）")
    private BigDecimal amount;

    @Schema(description = "交易后余额")
    private BigDecimal balanceAfter;

    @Schema(description = "商户名称")
    private String merchantName;

    @Schema(description = "交易时间")
    private LocalDateTime consumeTime;

    @Schema(description = "交易描述")
    private String description;

    @Schema(description = "开始时间")
    private LocalDateTime startDate;

    @Schema(description = "结束时间")
    private LocalDateTime endDate;
}
