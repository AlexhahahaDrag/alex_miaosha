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
@ApiModel(value = "ReceiptInfoVo", description = "小票比价-ReceiptInfoVo")
public class ReceiptInfoVo extends BaseVo<ReceiptInfoVo> {

    @JsonSerialize(using = Long2StringSerializer.class)
    @ApiModelProperty(value = "机构ID")
    private Long orgId;
    @JsonSerialize(using = Long2StringSerializer.class)
    @ApiModelProperty(value = "用户ID")
    private Long userId;
    @JsonSerialize(using = Long2StringSerializer.class)
    @ApiModelProperty(value = "超市购物卡ID")
    private Long marketCardId;
    @ApiModelProperty(value = "超市名")
    private String marketName;
    @ApiModelProperty(value = "PAPER/ELEC/TAKEOUT/PRICE_TAG")
    private String receiptType;
    @ApiModelProperty(value = "购买时间")
    private LocalDateTime purchaseTime;
    @ApiModelProperty(value = "折前总额")
    private BigDecimal totalAmount;
    @ApiModelProperty(value = "整单优惠")
    private BigDecimal orderDiscount;
    @ApiModelProperty(value = "实付")
    private BigDecimal payAmount;
    @ApiModelProperty(value = "CARD/CASH/OTHER")
    private String payWay;
    @ApiModelProperty(value = "OCR/DEFAULT/MANUAL")
    private String payWaySource;
    @ApiModelProperty(value = "OK/DIFF/PENDING")
    private String checkStatus;
    @JsonSerialize(using = Long2StringSerializer.class)
    @ApiModelProperty(value = "原图OSS文件ID")
    private Long fileInfoId;
    @ApiModelProperty(value = "原图时效签名直链")
    private String imageUrl;
    @ApiModelProperty(value = "图片SHA-256幂等键")
    private String imageHash;
    @ApiModelProperty(value = "识别原始JSON")
    private String ocrRaw;
    @ApiModelProperty(value = "备注")
    private String remark;
}
