package com.alex.finance.prepaidConsumeRecordT.entity;

import com.alex.common.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * description:  消费卡交易记录表类
 * author:       alex
 * createDate: 2025-04-30 08:21:48
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("prepaid_consume_record_t")
@Schema(name = "PrepaidConsumeRecordT对象", description = "消费卡交易记录表")
public class PrepaidConsumeRecordT extends BaseEntity<PrepaidConsumeRecordT>{

    @Schema(description = "卡号（关联prepaid_card_info_t.card_id）")
    @TableField("card_id")
    private Long cardId;

    @Schema(description = "交易流水号（业务唯一）")
    @TableField("order_no")
    private String orderNo;

    @Schema(description = "交易金额（正消费，负充值）")
    @TableField("amount")
    private BigDecimal amount;

    @Schema(description = "交易后余额")
    @TableField("balance_after")
    private BigDecimal balanceAfter;

    @Schema(description = "商户名称")
    @TableField("merchant_name")
    private String merchantName;

    @Schema(description = "交易时间")
    @TableField("consume_time")
    private LocalDateTime consumeTime;

    @Schema(description = "交易描述")
    @TableField("`description`")
    private String description;

}
