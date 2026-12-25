package com.alex.api.finance.vo.dict;

import com.alex.common.common.BaseVo;
import com.alex.common.validator.group.Insert;
import com.alex.common.validator.group.Update;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import jakarta.validation.constraints.NotBlank;

/**
 * description:  字典表Vo
 * author:       alex
 * createDate:   2022-10-13 17:47:15
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "DictInfoVo", description = "字典表Vo")
public class DictInfoVo extends BaseVo<DictInfoVo>{

    @Schema(description = "类别编码")
    @NotBlank(groups = {Insert.class, Update.class}, message = "类别编码不能为空！")
    private String typeCode;

    @Schema(description = "类别")
    @NotBlank(groups = {Insert.class, Update.class}, message = "类别不能为空！")
    private String typeName;

    @Schema(description = "分类编码")
    @NotBlank(groups = {Insert.class, Update.class}, message = "分类编码不能为空！")
    private String belongTo;

    @Schema(description = "分类")
    @NotBlank(groups = {Insert.class, Update.class}, message = "分类不能为空！")
    private String belongToName;

    @Schema(description = "排序")
    private Integer orderBy;

    @Schema(description = "是否有效")
    private String isValid;
}
