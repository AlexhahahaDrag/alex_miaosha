package com.alex.common.common;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@EqualsAndHashCode(callSuper = true)
@Data
public class BaseEntity<T extends Model<T>> extends Model<T> {

    @Schema(description = "id")
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "创建人")
    @TableField(value = "creator", fill = FieldFill.INSERT, updateStrategy = FieldStrategy.DEFAULT)
    private Long creator;

    @Schema(description = "创建时间")
    @TableField(value = "create_time", fill = FieldFill.INSERT, updateStrategy = FieldStrategy.DEFAULT)
    private LocalDateTime createTime;

    @Schema(description = "更新人")
    @TableField(value = "updater", fill = FieldFill.UPDATE, updateStrategy = FieldStrategy.DEFAULT)
    private Long updater;

    @Schema(description = "更新时间")
    @TableField(value = "update_time", fill = FieldFill.UPDATE, updateStrategy = FieldStrategy.DEFAULT)
    private LocalDateTime updateTime;

    @Schema(description = "操作人")
    @TableField(value = "operator", fill = FieldFill.INSERT_UPDATE, updateStrategy = FieldStrategy.DEFAULT)
    private Long operator;

    @Schema(description = "操作时间")
    @TableField(value = "operate_time", fill = FieldFill.INSERT_UPDATE, updateStrategy = FieldStrategy.DEFAULT)
    private LocalDateTime operateTime;

    @Schema(description = "删除人")
    @TableField(value = "deleter")
    private Long deleter;

    @Schema(description = "操作时间")
    @TableField(value = "delete_time")
    private LocalDateTime deleteTime;

    @Schema(description = "是否删除")
    @TableLogic
    @TableField(value = "is_delete", fill = FieldFill.INSERT, select = false)
    private Integer isDelete;
}
