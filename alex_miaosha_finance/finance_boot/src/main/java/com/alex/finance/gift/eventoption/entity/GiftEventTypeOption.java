package com.alex.finance.gift.eventoption.entity;

import com.alex.common.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@Getter
@Setter
@Accessors(chain = true)
@TableName("gift_event_type_option_t")
@Schema(name = "GiftEventTypeOption", description = "事由类型词典")
public class GiftEventTypeOption extends BaseEntity<GiftEventTypeOption> {

    @Schema(description = "组织ID，系统预设为0")
    @TableField("org_id")
    private Long orgId;

    @Schema(description = "创建用户ID，系统预设为0")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "类型：SYSTEM/CUSTOM")
    @TableField("option_type")
    private String optionType;

    @Schema(description = "预设 code，自定义为空")
    @TableField("event_code")
    private String eventCode;

    @Schema(description = "类型展示文案")
    @TableField("event_label")
    private String eventLabel;

    @Schema(description = "排序，系统预设使用")
    @TableField("sort_order")
    private Integer sortOrder;

    @Schema(description = "最近使用时间")
    @TableField("last_used_time")
    private LocalDateTime lastUsedTime;

    @Schema(description = "事由分类")
    @TableField("category")
    private String category;

    @Schema(description = "图标/Emoji")
    @TableField("icon")
    private String icon;

    @Schema(description = "状态: 0禁用, 1启用")
    @TableField("status")
    private Integer status;

    @Schema(description = "累计使用次数")
    @TableField("use_count")
    private Integer useCount;

    @Schema(description = "默认推荐金额")
    @TableField("default_amount")
    private java.math.BigDecimal defaultAmount;
}
