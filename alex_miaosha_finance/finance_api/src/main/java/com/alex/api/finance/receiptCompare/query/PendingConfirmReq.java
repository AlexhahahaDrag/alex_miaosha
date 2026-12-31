package com.alex.api.finance.receiptCompare.query;

import com.alex.api.finance.receiptCompare.vo.ProductVo;
import com.alex.common.config.Long2StringSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel(value = "PendingConfirmReq", description = "待归一明细确认请求")
public class PendingConfirmReq {

    @ApiModelProperty(value = "待确认明细ID列表")
    @JsonSerialize(contentUsing = Long2StringSerializer.class)
    private List<Long> itemIds;

    @JsonSerialize(using = Long2StringSerializer.class)
    @ApiModelProperty(value = "已有标准商品ID（与 newProduct 二选一）")
    private Long productId;

    @ApiModelProperty(value = "新建标准商品（不自动新建，仅人工确认时传入）")
    private ProductVo newProduct;
}
