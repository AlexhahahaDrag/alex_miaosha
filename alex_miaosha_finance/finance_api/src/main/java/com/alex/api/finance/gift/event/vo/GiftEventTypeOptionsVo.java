package com.alex.api.finance.gift.event.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@Accessors(chain = true)
@Schema(name = "GiftEventTypeOptionsVo", description = "事由类型下拉选项")
public class GiftEventTypeOptionsVo {

    @Schema(description = "系统预设类型")
    private List<GiftEventTypeItemVo> presets;

    @Schema(description = "家庭组共享的自定义类型")
    private List<GiftEventTypeItemVo> customs;
}
