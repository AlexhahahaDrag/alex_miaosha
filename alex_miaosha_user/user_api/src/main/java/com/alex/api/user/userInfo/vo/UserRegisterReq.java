package com.alex.api.user.userInfo.vo;

import com.alex.common.config.Long2StringSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * description: 手机号注册请求参数
 * author: alex
 */
@Getter
@Setter
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "UserRegisterReq", description = "手机号注册请求参数")
public class UserRegisterReq implements Serializable {

    @Schema(description = "手机号（11位）", requiredMode = Schema.RequiredMode.REQUIRED)
    private String mobile;

    @Schema(description = "登录密码（至少6位）", requiredMode = Schema.RequiredMode.REQUIRED)
    private String password;

    @Schema(description = "昵称（可选，默认取手机号）")
    private String nickName;

    @Schema(description = "图形验证码标识ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String captchaId;

    @Schema(description = "图形验证码内容", requiredMode = Schema.RequiredMode.REQUIRED)
    private String captchaCode;

    @Schema(description = "机构模式：CREATE(自建机构) | JOIN(申请加入已有机构)", requiredMode = Schema.RequiredMode.REQUIRED)
    private String orgMode;

    @Schema(description = "新建机构名称（orgMode=CREATE 时必填）")
    private String orgName;

    @Schema(description = "申请加入的目标机构ID（orgMode=JOIN 时必填）")
    @JsonSerialize(using = Long2StringSerializer.class)
    private Long targetOrgId;
}
