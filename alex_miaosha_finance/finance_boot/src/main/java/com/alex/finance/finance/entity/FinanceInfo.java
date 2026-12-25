package com.alex.finance.finance.entity;

import com.alex.common.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * description:  财务信息表类
 * author:       majf
 * createDate: 2022-10-10 18:02:03
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("finance_info")
@Schema(name = "FinanceInfo 对象", description = "财务信息表")
public class FinanceInfo extends BaseEntity<FinanceInfo> {

    @Schema(description = "名称")
    @TableField("name")
    private String name;

    @Schema(description = "类别编码")
    @TableField("type_code")
    private String typeCode;

    @Schema(description = "钱数")
    @TableField("amount")
    private BigDecimal amount;

    @Schema(description = "来源")
    @TableField("from_source")
    private String fromSource;

    @Schema(name = "incomeAndExpenses", description = "收支类型")
    @TableField("income_and_expenses")
    private String incomeAndExpenses;

    @Schema(name = "belongTo", description = "属于")
    @TableField("belong_to")
    private Long belongTo;

    @Schema(name = "infoDate", description = "业务日期")
    @TableField("info_date")
    private LocalDateTime infoDate;

    @Schema(description = "是否有效")
    @TableField(value = "is_valid", fill = FieldFill.INSERT)
    private String isValid;
}

