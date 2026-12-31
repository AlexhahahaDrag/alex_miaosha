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
@TableName("receipt_info_t")
@ApiModel(value = "ReceiptInfo对象", description = "小票比价-小票主表")
public class ReceiptInfo extends BaseEntity<ReceiptInfo> {

    @ApiModelProperty(value = "机构ID")
    @TableField("org_id")
    private Long orgId;
    @ApiModelProperty(value = "用户ID")
    @TableField("user_id")
    private Long userId;
    @ApiModelProperty(value = "超市购物卡ID（价签可空）")
    @TableField("market_card_id")
    private Long marketCardId;
    @ApiModelProperty(value = "PAPER/ELEC/TAKEOUT/PRICE_TAG")
    @TableField("receipt_type")
    private String receiptType;
    @ApiModelProperty(value = "购买时间")
    @TableField("purchase_time")
    private LocalDateTime purchaseTime;
    @ApiModelProperty(value = "折前总额")
    @TableField("total_amount")
    private BigDecimal totalAmount;
    @ApiModelProperty(value = "整单优惠")
    @TableField("order_discount")
    private BigDecimal orderDiscount;
    @ApiModelProperty(value = "实付")
    @TableField("pay_amount")
    private BigDecimal payAmount;
    @ApiModelProperty(value = "CARD/CASH/OTHER")
    @TableField("pay_way")
    private String payWay;
    @ApiModelProperty(value = "OCR/DEFAULT/MANUAL")
    @TableField("pay_way_source")
    private String payWaySource;
    @ApiModelProperty(value = "OK/DIFF/PENDING")
    @TableField("check_status")
    private String checkStatus;
    @ApiModelProperty(value = "原图OSS文件ID")
    @TableField("file_info_id")
    private Long fileInfoId;
    @ApiModelProperty(value = "图片SHA-256幂等键")
    @TableField("image_hash")
    private String imageHash;
    @ApiModelProperty(value = "识别原始JSON")
    @TableField("ocr_raw")
    private String ocrRaw;
    @ApiModelProperty(value = "备注")
    @TableField("remark")
    private String remark;
}
