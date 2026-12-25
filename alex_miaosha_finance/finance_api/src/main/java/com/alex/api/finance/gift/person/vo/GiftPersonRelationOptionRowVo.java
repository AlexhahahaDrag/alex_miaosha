package com.alex.api.finance.gift.person.vo;

import com.alex.common.config.Long2StringSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@Schema(name = "GiftPersonRelationOptionRowVo", description = "关系词典查询行")
public class GiftPersonRelationOptionRowVo {

    @JsonSerialize(using = Long2StringSerializer.class)
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "SYSTEM|CUSTOM")
    private String optionType;

    @Schema(description = "预设 code")
    private String relationCode;

    @Schema(description = "展示文案")
    private String relationLabel;
}
