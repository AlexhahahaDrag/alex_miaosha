package com.alex.api.finance.vo.finance;

import com.alex.common.common.BaseVo;
import com.alex.common.config.Long2StringSerializer;
import com.alex.common.validator.group.Insert;
import com.alex.common.validator.group.Update;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * description: 财务信息表Vo
 * author: majf
 * createDate: 2022-10-10 18:02:03
 * version: 1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "FinanceInfoVo", description = "财务信息表Vo")
public class FinanceInfoVo extends BaseVo<FinanceInfoVo> {

    @JsonSerialize(using = Long2StringSerializer.class)
    @Schema(name = "orgId", description = "家庭组/机构ID")
    private Long orgId;

    @NotBlank(groups = {Insert.class, Update.class}, message = "名称不能为空！")
    @Schema(name = "name", description = "名称")
    private String name;

    @NotBlank(groups = {Insert.class, Update.class}, message = "类别不能为空！")
    @Schema(name = "typeCode", description = "类别编码")
    private String typeCode;

    @Schema(description = "类别")
    private String typeName;

    @Schema(description = "类别或者名称")
    private String bigTypeCode;

    @Schema(name = "amount", description = "金额")
    private BigDecimal amount;

    @NotBlank(groups = {Insert.class, Update.class}, message = "来源不能为空！")
    @Schema(name = "fromSource", description = "来源编码")
    private String fromSource;

    @NotBlank(groups = {Insert.class, Update.class}, message = "收支类型不能为空！")
    @Schema(name = "incomeAndExpenses", description = "收支类型")
    private String incomeAndExpenses;

    @JsonSerialize(using = Long2StringSerializer.class)
    @Schema(name = "belongTo", description = "属于")
    private Long belongTo;

    @Schema(name = "infoDate", description = "业务日期")
    private LocalDateTime infoDate;

    @Schema(name = "isValid", description = "是否有效")
    private String isValid;

    @Schema(name = "belongToName", description = "属于")
    private String belongToName;

    @Schema(name = "infoDateStart", description = "开始业务日期")
    private LocalDate infoDateStart;

    @Schema(name = "infoDateEnd", description = "结束业务日期")
    private LocalDate infoDateEnd;

    @Schema(name = "infoDateEnd", description = "结束业务日期")
    private BigDecimal[] amountSearch;

    @JsonSerialize(using = Long2StringSerializer.class)
    @Schema(description = "销售订单id")
    private Long shopOrderId;

    @Schema(description = "类别编码列表(多选过滤)")
    private List<String> typeCodes;
}
