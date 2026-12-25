package com.alex.user.roleUserInfo.entity;

import com.alex.common.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * description:  用户角色信息表类
 * author:       majf
 * createDate: 2024-01-15 15:12:07
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("t_role_user_info")
@Schema(name = "RoleUserInfo对象", description = "用户角色信息表")
public class RoleUserInfo extends BaseEntity<RoleUserInfo>{

    @Schema(description = "角色id")
    @TableField("role_id")
    private String roleId;

    @Schema(description = "用户id")
    @TableField("user_id")
    private String userId;

    @Schema(description = "描述")
    @TableField("summary")
    private String summary;

    @Schema(description = "状态字典(is_valid) 1：有效 0:失效")
    @TableField("`status`")
    private String status;

}
