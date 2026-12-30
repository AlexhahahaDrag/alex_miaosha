package com.alex.api.finance.prepaidCardInfoT.vo;

import com.alex.common.common.BaseVo;
import com.alex.common.config.Long2StringSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * description:  消费卡信息表Vo
 * author:       alex
 * createDate:   2025-04-30 08:21:48
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "PrepaidCardConsumeVo", description = "消费卡消费Vo")
public class PrepaidCardConsumeVo extends BaseVo<PrepaidCardConsumeVo> {

    @Schema(description = "卡编码")
    @JsonSerialize(using = Long2StringSerializer.class)
    private String cardId;

    @Schema(description = "卡名称")
    private String cardName;

    @Schema(description = "当前操作人")
    @JsonSerialize(using = Long2StringSerializer.class)
    private Long userId;

    @Schema(description = "消费金额")
    private BigDecimal consumeAmount;

    @NotBlank(message = "操作类型不能为空")
    @Schema(description = "操作类型", requiredMode = Schema.RequiredMode.REQUIRED)
    private String type;

    @Schema(description = "消费日期")
    private LocalDateTime consumeTime;

    @Schema(description = "描述")
    private String description;
}
