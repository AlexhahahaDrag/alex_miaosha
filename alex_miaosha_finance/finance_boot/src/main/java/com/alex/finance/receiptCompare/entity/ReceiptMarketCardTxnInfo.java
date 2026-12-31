package com.alex.finance.receiptCompare.entity;

import com.alex.common.common.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Accessors(chain = true)
@TableName("receipt_market_card_txn_info_t")
@ApiModel(value = "ReceiptMarketCardTxnInfo对象", description = "小票比价-超市购物卡流水")
public class ReceiptMarketCardTxnInfo extends BaseEntity<ReceiptMarketCardTxnInfo> {

    @ApiModelProperty(value = "组织ID")
    @TableField("org_id")
    private Long orgId;
    @ApiModelProperty(value = "归属用户ID")
    @TableField("user_id")
    private Long userId;
    @ApiModelProperty(value = "超市购物卡ID")
    @TableField("market_card_id")
    private Long marketCardId;
    @ApiModelProperty(value = "INIT/RECHARGE/CONSUME/REVERSE/ADJUST")
    @TableField("txn_type")
    private String txnType;
    @ApiModelProperty(value = "变动金额（正负）")
    @TableField("amount")
    private BigDecimal amount;
    @ApiModelProperty(value = "变动后余额")
    @TableField("balance_after")
    private BigDecimal balanceAfter;
    @ApiModelProperty(value = "关联小票ID")
    @TableField("receipt_id")
    private Long receiptId;
    @ApiModelProperty(value = "交易时间")
    @TableField("txn_time")
    private LocalDateTime txnTime;
    @ApiModelProperty(value = "备注")
    @TableField("remark")
    private String remark;
}
