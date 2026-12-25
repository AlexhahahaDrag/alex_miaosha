package com.alex.api.finance.gift.event.vo;

import com.alex.common.config.Long2StringSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@Schema(name = "GiftEventTypeItemVo", description = "事由类型选项")
public class GiftEventTypeItemVo {

    @JsonSerialize(using = Long2StringSerializer.class)
    @Schema(description = "选项ID")
    private Long id;

    @Schema(description = "展示名称")
    private String name;

    @Schema(description = "编码 (预设使用)")
    private String eventCode;

    @Schema(description = "事由分类")
    private String category;

    @Schema(description = "图标/Emoji")
    private String icon;

    @Schema(description = "状态: 0禁用, 1启用")
    private Integer status;

    @Schema(description = "累计使用次数")
    private Integer useCount;

    @Schema(description = "默认推荐金额")
    private java.math.BigDecimal defaultAmount;

    @Schema(description = "排序值")
    private Integer sortOrder;
}
