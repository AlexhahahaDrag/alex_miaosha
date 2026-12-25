package com.alex.finance.dict.entity;

import com.alex.common.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * description:  字典表类
 * author:       alex
 * createDate: 2022-10-13 17:47:15
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("dict_info")
@Schema(name = "DictInfo对象", description = "字典表")
public class DictInfo extends BaseEntity<DictInfo>{

    @Schema(description = "名称")
    @TableField("type_code")
    private String typeCode;

    @Schema(description = "类别")
    @TableField("type_name")
    private String typeName;

    @Schema(description = "分类编码")
    private String belongTo;

    @Schema(description = "分类")
    private String belongToName;

    @Schema(description = "排序")
    private Integer orderBy;

    @Schema(description = "是否有效")
    @TableField("is_valid")
    private String isValid;

}
