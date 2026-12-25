package com.alex.product.entity.pmsBrand;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * description:  品牌类
 * author:       alex
 * createDate: 2023-03-05 21:39:54
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("pms_brand")
@Schema(name = "PmsBrand对象", description = "品牌")
public class PmsBrand {

    @Schema(description = "品牌id")
    @TableId(value = "brand_id", type = IdType.ASSIGN_ID)
    private Long brandId;

    @Schema(description = "品牌名")
    @TableField("`name`")
    private String name;

    @Schema(description = "品牌logo地址")
    @TableField("logo")
    private Long logo;

    @Schema(description = "介绍")
    @TableField("descript")
    private String descript;

    @Schema(description = "显示状态[0-不显示；1-显示]")
    @TableField("show_status")
    private Integer showStatus;

    @Schema(description = "检索首字母")
    @TableField("first_letter")
    private String firstLetter;

    @Schema(description = "排序")
    @TableField("sort")
    private Integer sort;

}
