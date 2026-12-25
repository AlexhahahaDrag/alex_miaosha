package com.alex.user.permissionInfo.entity;

import com.alex.common.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * description:  权限信息表类
 * author:       majf
 * createDate: 2024-01-16 15:43:56
 * version:      1.0.0
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("t_permission_info")
@Schema(name = "PermissionInfo对象", description = "权限信息表")
public class PermissionInfo extends BaseEntity<PermissionInfo>{

    @Schema(description = "权限编码")
    @TableField("permission_code")
    private String permissionCode;

    @Schema(description = "权限名称")
    @TableField("permission_name")
    private String permissionName;

    @Schema(description = "描述")
    @TableField("summary")
    private String summary;

    @Schema(description = "状态字典(is_valid) 1：有效 0:失效")
    @TableField("`status`")
    private String status;

    @Schema(description = "url")
    @TableField("`options`")
    private String options;

    @Schema(description = "parent_id")
    @TableField("parent_id")
    private Long parentId;
}
