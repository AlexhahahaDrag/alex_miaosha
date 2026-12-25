package com.alex.api.user.rolePermissionInfo.vo;

import com.alex.common.common.BaseVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * description:  角色权限信息表Vo
 * author:       majf
 * createDate:   2024-01-19 14:52:21
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "RolePermissionInfoVo", description = "角色权限信息表Vo")
public class RolePermissionInfoVo extends BaseVo<RolePermissionInfoVo>{

    @Schema(description = "角色id")
    private String roleId;

    @Schema(description = "权限id")
    private String permissionId;

    @Schema(description = "描述")
    private String summary;

    @Schema(description = "状态,字典(is_valid) 1：有效,0:失效)")
    private String status;

}
