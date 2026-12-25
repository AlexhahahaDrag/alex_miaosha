package com.alex.user.orgUserInfo.entity;

import com.alex.common.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * description:  用户公司信息表类
 * author:       majf
 * createDate: 2024-01-15 15:12:05
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("t_org_user_info")
@Schema(name = "OrgUserInfo对象", description = "用户公司信息表")
public class OrgUserInfo extends BaseEntity<OrgUserInfo>{

    @Schema(description = "公司角色id")
    @TableField("org_id")
    private String orgId;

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
