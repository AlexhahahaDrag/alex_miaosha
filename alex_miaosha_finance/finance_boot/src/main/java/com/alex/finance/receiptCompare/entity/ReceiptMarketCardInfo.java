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

@Getter
@Setter
@Accessors(chain = true)
@TableName("receipt_market_card_info_t")
@ApiModel(value = "ReceiptMarketCardInfo对象", description = "小票比价-超市购物卡")
public class ReceiptMarketCardInfo extends BaseEntity<ReceiptMarketCardInfo> {

    @ApiModelProperty(value = "组织ID")
    @TableField("org_id")
    private Long orgId;
    @ApiModelProperty(value = "归属用户ID")
    @TableField("user_id")
    private Long userId;
    @ApiModelProperty(value = "超市名")
    @TableField("market_name")
    private String marketName;
    @ApiModelProperty(value = "别名，逗号分隔")
    @TableField("aliases")
    private String aliases;
    @ApiModelProperty(value = "是否有储值卡：1-是，0-现金超市")
    @TableField("has_card")
    private Integer hasCard;
    @ApiModelProperty(value = "当前余额")
    @TableField("current_balance")
    private BigDecimal currentBalance;
    @ApiModelProperty(value = "状态")
    @TableField("status")
    private String status;
    @ApiModelProperty(value = "备注")
    @TableField("remark")
    private String remark;
}
