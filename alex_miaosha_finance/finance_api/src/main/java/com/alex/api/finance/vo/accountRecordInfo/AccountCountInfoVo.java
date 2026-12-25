package com.alex.api.finance.vo.accountRecordInfo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * description:  Vo
 * author:       alex
 * createDate:   2023-04-08 16:27:39
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "AccountCountInfoVo", description = "过期单据账号统计对象")
public class AccountCountInfoVo {

    @Schema(description = "账号")
    private String account;

    @Schema(description = "账号名称")
    private String accountName;

    @Schema(description = "数量")
    private Long num;
}
