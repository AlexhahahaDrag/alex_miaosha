package com.alex.common.common;

import com.alex.common.config.Long2StringSerializer;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

@EqualsAndHashCode
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class BaseVo<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "id")
    @JsonSerialize(using = Long2StringSerializer.class)
    private Long id;

    @JsonSerialize(using = Long2StringSerializer.class)
    @Schema(description = "创建人")
    private Long creator;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @JsonSerialize(using = Long2StringSerializer.class)
    @Schema(description = "更新人")
    private Long updater;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @JsonSerialize(using = Long2StringSerializer.class)
    @Schema(description = "操作人")
    private Long operator;

    @Schema(description = "操作时间")
    private LocalDateTime operateTime;

    @JsonSerialize(using = Long2StringSerializer.class)
    @Schema(description = "删除人")
    private Long deleter;

    @Schema(description = "操作时间")
    private LocalDateTime deleteTime;

    @Schema(description = "是否删除")
    private Integer isDelete;
}
