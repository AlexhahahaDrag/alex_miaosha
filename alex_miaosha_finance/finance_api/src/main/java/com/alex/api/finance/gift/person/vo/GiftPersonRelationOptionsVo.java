package com.alex.api.finance.gift.person.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@Accessors(chain = true)
@Schema(name = "GiftPersonRelationOptionsVo", description = "联系人关系下拉选项")
public class GiftPersonRelationOptionsVo {

    @Schema(description = "系统预设关系")
    private List<GiftPersonRelationItemVo> presets;

    @Schema(description = "当前用户私有的自定义关系")
    private List<GiftPersonRelationItemVo> customs;
}
