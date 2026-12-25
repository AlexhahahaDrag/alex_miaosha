package com.alex.api.user.tUserLogin.vo;

import com.alex.common.common.BaseVo;
import com.alex.common.config.Long2StringSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * description:  用户登录表Vo
 * author:       alex
 * createDate:   2023-02-16 14:11:55
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "TUserLoginVo", description = "用户登录表Vo")
public class TUserLoginVo extends BaseVo<TUserLoginVo>{

    @Schema(description = "用户id")
    @JsonSerialize(using = Long2StringSerializer.class)
    private Long userId;

    @Schema(description = "最后登录时间")
    private LocalDateTime lastLoginTime;

    @Schema(description = "token在redis中对应的tokenId")
    private String tokenId;

    @Schema(description = "系统")
    private String os;

    @Schema(description = "登录浏览器")
    private String broswer;

    @Schema(description = "登录IP")
    private String loginIp;

    @Schema(description = "登录地址")
    private String loginLocation;
}
