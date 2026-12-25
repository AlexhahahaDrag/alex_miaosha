package com.alex.user.roleInfo.entity;

import com.alex.common.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * description:  角色信息表类
 * author:       majf
 * createDate: 2024-01-14 21:56:18
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("t_role_info")
@Schema(name = "RoleInfo对象", description = "角色信息表")
public class RoleInfo extends BaseEntity<RoleInfo>{

    @Schema(description = "角色编码")
    @TableField("role_code")
    private String roleCode;

    @Schema(description = "角色名称")
    @TableField("role_name")
    private String roleName;

    @Schema(description = "描述")
    @TableField("summary")
    private String summary;

    @Schema(description = "状态字典(is_valid) 1：有效 0:失效")
    @TableField("`status`")
    private String status;

}
