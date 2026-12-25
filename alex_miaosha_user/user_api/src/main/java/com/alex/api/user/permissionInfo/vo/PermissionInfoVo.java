package com.alex.api.user.permissionInfo.vo;

import com.alex.common.common.BaseVo;
import com.alex.common.config.Long2StringSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * description:  权限信息表Vo
 * author:       majf
 * createDate:   2024-01-16 15:43:56
 * version:      1.0.0
 */
@Getter
@Setter
@Schema(name = "PermissionInfoVo", description = "权限信息表Vo")
public class PermissionInfoVo extends BaseVo<PermissionInfoVo>{

    @Schema(description = "权限编码")
    private String permissionCode;

    @Schema(description = "权限名称")
    private String permissionName;

    @Schema(description = "描述")
    private String summary;

    @Schema(description = "状态,字典(is_valid) 1：有效,0:失效)")
    private String status;

    @Schema(description = "url")
    private String options;

    @Schema(description = "parent_id")
    @JsonSerialize(using = Long2StringSerializer.class)
    private Long parentId;

    @Schema(description = "子权限")
    private List<PermissionInfoVo> children;
}
