package com.alex.api.user.orgInfo.vo;

import com.alex.common.common.BaseVo;
import com.alex.common.config.Long2StringSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * description:  机构表Vo
 * author:       alex
 * createDate:   2023-12-15 12:00:32
 * version:      1.0.0
 */
@Getter
@Setter
@Schema(name = "OrgInfoVo", description = "机构表Vo")
public class OrgInfoVo extends BaseVo<OrgInfoVo>{

    @Schema(description = "机构编码")
    private String orgCode;

    @Schema(description = "机构名称")
    private String orgName;

    @Schema(description = "机构简称")
    private String orgShortName;

    @Schema(description = "父级机构id")
    @JsonSerialize(using = Long2StringSerializer.class)
    private Long parentId;

    @Schema(description = "简介最多150字")
    private String summary;

    @Schema(description = "状态,字典(is_valid) 1：有效,0:失效)")
    private String status;

    @Schema(description = "父级机构名称")
    private String parentOrgName;

    @Schema(description = "子机构")
    private List<OrgInfoVo> children;
}
