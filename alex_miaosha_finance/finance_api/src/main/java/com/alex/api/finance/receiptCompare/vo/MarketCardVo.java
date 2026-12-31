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

@Getter
@Setter
@Accessors(chain = true)
@ApiModel(value = "MarketCardVo", description = "小票比价-MarketCardVo")
public class MarketCardVo extends BaseVo<MarketCardVo> {

    @JsonSerialize(using = Long2StringSerializer.class)
    @ApiModelProperty(value = "机构ID")
    private Long orgId;
    @JsonSerialize(using = Long2StringSerializer.class)
    @ApiModelProperty(value = "用户ID")
    private Long userId;
    @ApiModelProperty(value = "超市名")
    private String marketName;
    @ApiModelProperty(value = "别名，逗号分隔")
    private String aliases;
    @ApiModelProperty(value = "是否有储值卡：1-是，0-现金超市")
    private Integer hasCard;
    @ApiModelProperty(value = "当前余额")
    private BigDecimal currentBalance;
    @ApiModelProperty(value = "状态")
    private String status;
    @ApiModelProperty(value = "备注")
    private String remark;
}
