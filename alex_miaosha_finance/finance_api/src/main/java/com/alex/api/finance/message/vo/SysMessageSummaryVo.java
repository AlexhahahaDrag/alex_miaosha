package com.alex.api.finance.message.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 消息中心未读汇总统计 VO
 */
@Getter
@Setter
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(name = "SysMessageSummaryVo", description = "消息中心未读汇总统计")
public class SysMessageSummaryVo {

    @Schema(description = "总未读消息数")
    private Long unreadTotal = 0L;

    @Schema(description = "系统消息未读数")
    private Long systemUnread = 0L;

    @Schema(description = "礼尚往来事件提醒未读数")
    private Long giftEventUnread = 0L;

    @Schema(description = "人情回礼备忘未读数")
    private Long giftReturnUnread = 0L;

    @Schema(description = "消费券到期提醒未读数")
    private Long couponExpireUnread = 0L;

    @Schema(description = "猫超卡/预付卡到期提醒未读数")
    private Long cardExpireUnread = 0L;
}
