package com.alex.finance.gift.personoption.entity;

import com.alex.common.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 联系人关系词典：系统预设 + 用户自定义。
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("gift_person_relation_option_t")
@Schema(name = "GiftPersonRelationOption", description = "联系人关系词典")
public class GiftPersonRelationOption extends BaseEntity<GiftPersonRelationOption> {

    @Schema(description = "组织ID")
    @TableField("org_id")
    private Long orgId;

    @Schema(description = "归属用户ID，系统预设为0")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "类型：SYSTEM/CUSTOM")
    @TableField("option_type")
    private String optionType;

    @Schema(description = "预设 code，自定义为空")
    @TableField("relation_code")
    private String relationCode;

    @Schema(description = "关系展示文案")
    @TableField("relation_label")
    private String relationLabel;

    @Schema(description = "排序，系统预设使用")
    @TableField("sort_order")
    private Integer sortOrder;

    @Schema(description = "最近使用时间")
    @TableField("last_used_time")
    private LocalDateTime lastUsedTime;
}
