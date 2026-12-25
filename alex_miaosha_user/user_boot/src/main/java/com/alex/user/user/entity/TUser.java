package com.alex.user.user.entity;

import com.alex.common.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * description:  管理员表类
 * author:       alex
 * createDate: 2022-12-26 17:20:38
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("t_user")
@Schema(name = "TUser 对象", description = "管理员表")
public class TUser extends BaseEntity<TUser>{

    @Schema(description = "用户名")
    @TableField("username")
    private String username;

    @Schema(description = "密码")
    @TableField("`password`")
    private String password;

    @Schema(description = "性别(1:男2:女)")
    @TableField("gender")
    private String gender;

    @Schema(description = "个人头像")
    @TableField("avatar")
    private Long avatar;

    @Schema(description = "邮箱")
    @TableField("email")
    private String email;

    @Schema(description = "出生年月日")
    @TableField("birthday")
    private LocalDateTime birthday;

    @Schema(description = "手机")
    @TableField("mobile")
    private String mobile;

    @Schema(description = "邮箱验证码")
    @TableField("valid_code")
    private String validCode;

    @Schema(description = "自我简介最多150字")
    @TableField("summary")
    private String summary;

    @Schema(description = "状态")
    @TableField("`status`")
    private String status;

    @Schema(description = "昵称")
    @TableField("nick_name")
    private String nickName;

    @Schema(description = "QQ号")
    @TableField("qq_number")
    private String qqNumber;

    @Schema(description = "微信号")
    @TableField("we_chat")
    private String weChat;

    @Schema(description = "职业")
    @TableField("occupation")
    private String occupation;

    @Schema(description = "github地址")
    @TableField("github")
    private String github;

    @Schema(description = "gitee地址")
    @TableField("gitee")
    private String gitee;

    @Schema(description = "拥有的角色uid")
    @TableField("role_id")
    private String roleId;

    @Schema(description = "履历")
    @TableField("person_resume")
    private String personResume;

}
