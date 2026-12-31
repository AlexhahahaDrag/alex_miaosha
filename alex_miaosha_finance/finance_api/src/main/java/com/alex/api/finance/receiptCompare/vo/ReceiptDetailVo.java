package com.alex.api.finance.receiptCompare.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel(value = "ReceiptDetailVo", description = "小票详情（主表+明细）")
public class ReceiptDetailVo {

    @ApiModelProperty(value = "小票主信息")
    private ReceiptInfoVo receipt;

    @ApiModelProperty(value = "商品明细")
    private List<ReceiptItemVo> items;

    @ApiModelProperty(value = "是否为重复图片上传命中已有小票")
    private boolean duplicate;
}
