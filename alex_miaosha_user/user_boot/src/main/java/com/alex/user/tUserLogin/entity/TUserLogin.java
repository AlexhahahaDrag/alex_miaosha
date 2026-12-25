package com.alex.user.tUserLogin.entity;

import com.alex.common.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * description:  用户登录表类
 * author:       alex
 * createDate: 2023-02-16 14:11:55
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("t_user_login")
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(name = "TUserLogin 对象", description = "用户登录表")
public class TUserLogin extends BaseEntity<TUserLogin>{

    @Schema(description = "用户 id")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "用户名")
    @TableField(exist = false)
    private String username;

    @Schema(description = "昵称")
    @TableField(exist = false)
    private String nickName;

    @Schema(description = "最后登录时间")
    @TableField("last_login_time")
    private LocalDateTime lastLoginTime;

    @Schema(description = "token在redis中对应的tokenId")
    @TableField("token_id")
    private String tokenId;

    @Schema(description = "token信息")
    @TableField("token")
    private String token;

    @Schema(description = "系统")
    @TableField("os")
    private String os;

    @Schema(description = "登录浏览器")
    @TableField("broswer")
    private String broswer;

    @Schema(description = "登录IP")
    @TableField("login_ip")
    private String loginIp;

    @Schema(description = "登录地址")
    @TableField("login_location")
    private String loginLocation;
}
