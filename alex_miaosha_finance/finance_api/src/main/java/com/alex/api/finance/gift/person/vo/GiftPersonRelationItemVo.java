package com.alex.api.finance.gift.person.vo;

import com.alex.common.config.Long2StringSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@Schema(name = "GiftPersonRelationItemVo", description = "联系人关系选项")
public class GiftPersonRelationItemVo {

    @JsonSerialize(using = Long2StringSerializer.class)
    @Schema(description = "词典主键")
    private Long id;

    @Schema(description = "关系名称")
    private String name;
}
