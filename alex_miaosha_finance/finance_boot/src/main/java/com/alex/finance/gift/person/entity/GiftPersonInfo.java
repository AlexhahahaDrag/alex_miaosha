package com.alex.finance.gift.person.entity;

import com.alex.common.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * description: 礼尚往来人员表
 * author: alex
 * version: 1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("gift_person_info_t")
@Schema(name = "GiftPersonInfo对象", description = "礼尚往来人员表")
public class GiftPersonInfo extends BaseEntity<GiftPersonInfo> {

    @Schema(description = "组织ID")
    @TableField("org_id")
    private Long orgId;

    @Schema(description = "归属用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "绑定系统用户ID")
    @TableField("bind_user_id")
    private Long bindUserId;

    @Schema(description = "人员姓名")
    @TableField("person_name")
    private String personName;

    @Schema(description = "手机号")
    @TableField("phone")
    private String phone;

    @Schema(description = "头像 OSS 文件ID")
    @TableField(value = "avatar", updateStrategy = FieldStrategy.ALWAYS)
    private Long avatar;

    @Schema(description = "关系类型")
    @TableField("relation_type")
    private String relationType;

    @Schema(description = "备注")
    @TableField("remark")
    private String remark;

    @Schema(description = "关系等级: CORE核心, IMPORTANT重要, NORMAL普通, WEAK弱关系")
    @TableField("relation_grade")
    private String relationGrade;
}
