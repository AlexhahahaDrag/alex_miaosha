package com.alex.api.finance.receiptCompare.vo;

import com.alex.common.common.BaseVo;
import com.alex.common.config.Long2StringSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Accessors(chain = true)
@ApiModel(value = "MarketCardTxnVo", description = "小票比价-MarketCardTxnVo")
public class MarketCardTxnVo extends BaseVo<MarketCardTxnVo> {

    @JsonSerialize(using = Long2StringSerializer.class)
    @ApiModelProperty(value = "机构ID")
    private Long orgId;
    @JsonSerialize(using = Long2StringSerializer.class)
    @ApiModelProperty(value = "用户ID")
    private Long userId;
    @JsonSerialize(using = Long2StringSerializer.class)
    @ApiModelProperty(value = "超市购物卡ID")
    private Long marketCardId;
    @ApiModelProperty(value = "INIT/RECHARGE/CONSUME/REVERSE/ADJUST")
    private String txnType;
    @ApiModelProperty(value = "变动金额（正负）")
    private BigDecimal amount;
    @ApiModelProperty(value = "变动后余额")
    private BigDecimal balanceAfter;
    @JsonSerialize(using = Long2StringSerializer.class)
    @ApiModelProperty(value = "关联小票ID")
    private Long receiptId;
    @ApiModelProperty(value = "交易时间")
    private LocalDateTime txnTime;
    @ApiModelProperty(value = "备注")
    private String remark;
}
