package com.alex.finance.gift.record.entity;

import com.alex.common.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * description: 礼尚往来礼金记录表
 * author: alex
 * version: 1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("gift_record_info_t")
@Schema(name = "GiftRecordInfo对象", description = "礼尚往来礼金记录表")
public class GiftRecordInfo extends BaseEntity<GiftRecordInfo> {

    @Schema(description = "组织ID")
    @TableField("org_id")
    private Long orgId;

    @Schema(description = "归属用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "事件ID")
    @TableField("event_id")
    private Long eventId;

    @Schema(description = "送礼人员ID")
    @TableField("giver_person_id")
    private Long giverPersonId;

    @Schema(description = "收礼人员ID")
    @TableField("receiver_person_id")
    private Long receiverPersonId;

    @Schema(description = "关联原始收礼记录ID")
    @TableField("related_record_id")
    private Long relatedRecordId;

    @Schema(description = "礼金方向：GIVE/RECEIVE/RETURN")
    @TableField("direction")
    private String direction;

    @Schema(description = "金额")
    @TableField("amount")
    private BigDecimal amount;

    @Schema(description = "礼金时间")
    @TableField("pay_time")
    private LocalDateTime payTime;

    @Schema(description = "是否已回礼")
    @TableField("returned_flag")
    private Integer returnedFlag;

    @Schema(description = "备注")
    @TableField("remark")
    private String remark;
}
