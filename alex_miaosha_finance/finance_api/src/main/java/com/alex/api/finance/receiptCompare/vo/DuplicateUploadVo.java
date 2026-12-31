package com.alex.api.finance.receiptCompare.vo;

import com.alex.common.config.Long2StringSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@ApiModel(value = "DuplicateUploadVo", description = "重复图片上传定位信息")
public class DuplicateUploadVo {

    @JsonSerialize(using = Long2StringSerializer.class)
    @ApiModelProperty(value = "已有小票ID")
    private Long receiptId;

    @ApiModelProperty(value = "超市名")
    private String marketName;

    @ApiModelProperty(value = "购买时间")
    private LocalDateTime purchaseTime;
}
