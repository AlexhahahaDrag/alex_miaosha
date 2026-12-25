package com.alex.api.user.roleUserInfo.vo;

import com.alex.common.common.BaseVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * description:  用户角色信息表Vo
 * author:       majf
 * createDate:   2024-01-15 15:12:07
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "RoleUserInfoVo", description = "用户角色信息表Vo")
public class RoleUserInfoVo extends BaseVo<RoleUserInfoVo>{

    @Schema(description = "角色id")
    private String roleId;

    @Schema(description = "用户id")
    private String userId;

    @Schema(description = "描述")
    private String summary;

    @Schema(description = "状态,字典(is_valid) 1：有效,0:失效)")
    private String status;
}
