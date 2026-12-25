package com.alex.api.finance.vo.finance;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.handler.inter.IExcelDataModel;
import cn.afterturn.easypoi.handler.inter.IExcelModel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * description: 财务信息表Vo
 * author: majf
 * createDate: 2022-10-10 18:02:03
 * version: 1.0.0
 */
@Data
@Accessors(chain = true)
@Schema(name = "ImportFinanceInfoVo", description = "导入财务信息表")
public class ImportFinanceInfoVo implements Serializable, IExcelModel, IExcelDataModel {

    @Excel(name = "名称")
    @Schema(name = "name", description = "名称")
    private String name;

    @Excel(name = "类别")
    @Schema(name = "typeCode", description = "类别编码")
    private String typeCode;

    @Schema(description = "类别")
    private String typeName;

    @Excel(name = "金额")
    @Schema(name = "amount", description = "金额")
    private BigDecimal amount;

    @Excel(name = "来源", dict = "pay_way")
    @Schema(name = "fromSource", description = "来源")
    private String fromSource;

    @Excel(name = "收支类型", dict = "income_expense_type")
    @Schema(name = "incomeAndExpenses", description = "收支类型")
    private String incomeAndExpenses;

    @Schema(name = "isValid", description = "是否有效")
    private Integer isValid;

    @Excel(name = "人员")
    private Long belongTo;

    @Excel(name = "日期")
    @Schema(name = "infoDate", description = "业务日期")
    private LocalDateTime infoDate;

    @Excel(name = "信息")
    private String errorMsg;

    private Integer rowNum;

    @Override
    public String getErrorMsg() {
        return errorMsg;
    }

    @Override
    public void setErrorMsg(String errorMsg) {
        this.errorMsg = errorMsg;
    }

    @Override
    public Integer getRowNum() {
        return rowNum;
    }

    @Override
    public void setRowNum(Integer rowNum) {
        this.rowNum = rowNum;
    }
}
