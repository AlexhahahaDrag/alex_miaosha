package com.alex.finance.accountRecordInfo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * description:  类
 * author:       alex
 * createDate: 2023-04-08 16:27:39
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("account_record_info")
@Schema(name = "AccountRecordInfo对象", description = "")
public class AccountRecordInfo {

    @Schema(description = "id")
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "名称")
    @TableField("`name`")
    private String name;

    @Schema(description = "有效期")
    @TableField("avli_date")
    private LocalDateTime avliDate;

    @Schema(description = "金额")
    @TableField("amount")
    private BigDecimal amount;

    @Schema(description = "账号")
    @TableField("`account`")
    private String account;

    @Schema(description = "是否发送提醒")
    @TableField("is_send")
    private Integer isSend;
}
