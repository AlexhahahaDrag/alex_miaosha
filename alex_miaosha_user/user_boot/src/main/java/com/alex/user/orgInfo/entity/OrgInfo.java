package com.alex.user.orgInfo.entity;

import com.alex.common.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * description:  机构表类
 * author:       alex
 * createDate: 2023-12-15 12:00:32
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("t_org_info")
@Schema(name = "OrgInfo对象", description = "机构表")
public class OrgInfo extends BaseEntity<OrgInfo>{

    @Schema(description = "机构编码")
    @TableField("org_code")
    private String orgCode;

    @Schema(description = "机构名称")
    @TableField("org_name")
    private String orgName;

    @Schema(description = "机构简称")
    @TableField("org_short_name")
    private String orgShortName;

    @Schema(description = "父级机构id")
    @TableField("parent_id")
    private Long parentId;

    @Schema(description = "简介最多50字")
    @TableField("summary")
    private String summary;

    @Schema(description = "状态字典(is_valid) 1：有效 0:失效")
    @TableField("`status`")
    private String status;

}
