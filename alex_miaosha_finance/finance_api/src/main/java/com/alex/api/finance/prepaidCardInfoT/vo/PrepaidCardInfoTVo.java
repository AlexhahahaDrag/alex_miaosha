package com.alex.api.finance.prepaidCardInfoT.vo;

import com.alex.common.common.BaseVo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.alex.common.config.Long2StringSerializer;
import com.baomidou.mybatisplus.annotation.Version;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * description:  消费卡信息表Vo
 * author:       alex
 * createDate:   2025-04-30 08:21:48
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "PrepaidCardInfoTVo", description = "消费卡信息表Vo")
public class PrepaidCardInfoTVo extends BaseVo<PrepaidCardInfoTVo>{

    @Schema(description = "卡号（业务唯一标识）")
    @JsonSerialize(using = Long2StringSerializer.class)
    private String cardId;

    @Schema(description = "卡名称")
    private String cardName;

    @JsonSerialize(using = Long2StringSerializer.class)
    @Schema(description = "持卡人ID")
    private Long userId;

    @Schema(description = "初始金额")
    private BigDecimal initialBalance;

    @Schema(description = "当前余额")
    private BigDecimal currentBalance;

    @Schema(description = "过期日期")
    private LocalDateTime expireDate;

    @Schema(description = "状态（正常/冻结/挂失/过期）")
    private String cardStatus;

    @Schema(description = "版本")
    @Version
    private Integer version;

    @Schema(description = "排序")
    private Integer orderNo;
}
