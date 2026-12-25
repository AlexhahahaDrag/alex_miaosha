package com.alex.api.finance.message.vo;

import com.alex.common.common.BaseVo;
import com.alex.common.config.Long2StringSerializer;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 系统消息与业务到期提醒 VO
 */
@Getter
@Setter
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(name = "SysMessageInfoVo", description = "系统消息与业务到期提醒视图对象")
public class SysMessageInfoVo extends BaseVo<SysMessageInfoVo> {

    @JsonSerialize(using = Long2StringSerializer.class)
    @Schema(description = "所属机构ID")
    private Long orgId;

    @JsonSerialize(using = Long2StringSerializer.class)
    @Schema(description = "接收用户ID")
    private Long userId;

    @Schema(description = "消息大类：SYSTEM / GIFT_EVENT / COUPON_EXPIRE / CARD_EXPIRE")
    private String msgType;

    @Schema(description = "子类型：WELCOME / ANNOUNCE / D_DAY / D_MINUS_1 / D_MINUS_3")
    private String subType;

    @Schema(description = "优先级：HIGH / MEDIUM / NORMAL")
    private String priority;

    @Schema(description = "消息标题")
    private String title;

    @Schema(description = "消息正文")
    private String content;

    @Schema(description = "关联业务主键ID（字符串防精度丢失）")
    private String bizId;

    @Schema(description = "关联业务类型：GIFT_EVENT / COUPON / ACCOUNT_RECORD / PREPAID_CARD / SYSTEM")
    private String bizType;

    @Schema(description = "跳转路由路径")
    private String jumpUrl;

    @Schema(description = "阅读状态：0-未读，1-已读")
    private Integer readStatus;

    @Schema(description = "阅读时间")
    private LocalDateTime readTime;

    @Schema(description = "幂等防重键")
    private String dedupKey;

    @Schema(description = "提醒归属日期")
    private LocalDate remindDate;

    @Schema(description = "关键词过滤（匹配标题或内容）")
    private String keyword;

    @Schema(description = "仅查询未读消息")
    private Boolean onlyUnread;
}
