package com.alex.api.user.orgUserInfo.vo;

import com.alex.common.common.BaseVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * description:  用户公司信息表Vo
 * author:       majf
 * createDate:   2024-01-15 15:12:05
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "OrgUserInfoVo", description = "用户公司信息表Vo")
public class OrgUserInfoVo extends BaseVo<OrgUserInfoVo>{

    @Schema(description = "公司角色id")
    private String orgId;

    @Schema(description = "用户id")
    private String userId;

    @Schema(description = "描述")
    private String summary;

    @Schema(description = "状态,字典(is_valid) 1：有效,0:失效)")
    private String status;

    @Schema(description = "用户名（关联展示）")
    private String username;

    @Schema(description = "用户昵称（关联展示）")
    private String nickName;

    @Schema(description = "手机号（关联展示）")
    private String mobile;

    @Schema(description = "是否审批通过（true通过/false拒绝）")
    private Boolean approved;

}
