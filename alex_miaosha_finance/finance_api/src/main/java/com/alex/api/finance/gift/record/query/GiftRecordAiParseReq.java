package com.alex.api.finance.gift.record.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;

@Data
@Accessors(chain = true)
@Schema(name = "GiftRecordAiParseReq", description = "自然语言智能记账解析请求")
public class GiftRecordAiParseReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "记账自然语言内容不能为空")
    @Schema(description = "自然语言文本（例如：今天下午参加老同学王强儿子满月酒，在喜来登随了600元红包）", requiredMode = Schema.RequiredMode.REQUIRED)
    private String content;

    @Schema(description = "默认流水方向（可选：GIVE 随礼 / RECEIVE 收礼，若自然语言中未提及则默认此值）")
    private String defaultDirection;
}
