package com.alex.api.finance.gift.person.vo;

import com.alex.api.oss.fileInfo.vo.FileInfoVo;
import com.alex.common.common.BaseVo;
import com.alex.common.config.Long2StringSerializer;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(name = "GiftPersonInfoVo", description = "gift person vo")
public class GiftPersonInfoVo extends BaseVo<GiftPersonInfoVo> {

    @JsonSerialize(using = Long2StringSerializer.class)
    @Schema(description = "org id")
    private Long orgId;

    @JsonSerialize(using = Long2StringSerializer.class)
    @Schema(description = "user id")
    private Long userId;

    @JsonSerialize(using = Long2StringSerializer.class)
    @Schema(description = "bound system user id")
    private Long bindUserId;

    @Schema(description = "person name")
    private String personName;

    @Schema(description = "phone")
    private String phone;

    @JsonSerialize(using = Long2StringSerializer.class)
    @Schema(description = "avatar file id")
    private Long avatar;

    /** 只读：OSS 回填，勿写回 entity */
    @Schema(description = "avatar file info")
    private FileInfoVo fileInfoVo;

    @Schema(description = "relation type")
    private String relationType;

    @JsonSerialize(using = Long2StringSerializer.class)
    @Schema(description = "relation option id")
    private Long relationOptionId;

    @Schema(description = "remark")
    private String remark;

    @Schema(description = "relation grade: CORE, IMPORTANT, NORMAL, WEAK")
    private String relationGrade;
}
