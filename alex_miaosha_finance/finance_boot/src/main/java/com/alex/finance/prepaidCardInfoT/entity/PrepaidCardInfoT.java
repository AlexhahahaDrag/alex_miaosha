package com.alex.finance.prepaidCardInfoT.entity;

import com.alex.common.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.Version;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * description:  消费卡信息表类
 * author:       alex
 * createDate: 2025-04-30 08:21:48
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("prepaid_card_info_t")
@Schema(name = "PrepaidCardInfoT对象", description = "消费卡信息表")
public class PrepaidCardInfoT extends BaseEntity<PrepaidCardInfoT>{

    @Schema(description = "卡号（业务唯一标识）")
    @TableField("card_id")
    private Long cardId;

    @Schema(description = "卡名称")
    @TableField("card_name")
    private String cardName;

    @Schema(description = "持卡人ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "初始金额")
    @TableField("initial_balance")
    private BigDecimal initialBalance;

    @Schema(description = "当前余额")
    @TableField("current_balance")
    private BigDecimal currentBalance;

    @Schema(description = "过期日期")
    @TableField("expire_date")
    private LocalDateTime expireDate;

    @Schema(description = "状态（正常/冻结/挂失/过期）")
    @TableField("card_status")
    private String cardStatus;

    @Schema(description = "版本")
    @TableField("version")
    @Version
    private Integer version;

    @Schema(description = "排序")
    @TableField("order_no")
    private Integer orderNo;
}
