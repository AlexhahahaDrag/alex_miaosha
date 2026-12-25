package com.alex.api.finance.vo.accountRecordInfo;

import com.alex.common.config.Long2StringSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * description:  Vo
 * author:       alex
 * createDate:   2023-04-08 16:27:39
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "AccountRecordInfoVo", description = "Vo")
public class AccountRecordInfoVo {

    @Schema(description = "id")
    @JsonSerialize(using = Long2StringSerializer.class)
    private Long id;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "有效期")
    private LocalDateTime avliDate;

    @Schema(description = "金额")
    private BigDecimal amount;

    @Schema(description = "账号")
    private String account;

    @Schema(description = "账号名称")
    private String accountName;

    @Schema(description = "是否发送提醒")
    private Integer isSend;

    @Schema(description = "状态")
    private Integer status;
}
