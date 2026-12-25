package com.alex.finance.accountRecordInfo.controller;

import com.alex.api.finance.vo.accountRecordInfo.AccountCountInfoVo;
import com.alex.api.finance.vo.accountRecordInfo.AccountRecordInfoVo;
import com.alex.base.common.Result;
import com.alex.common.annotations.AvoidRepeatableCommit;
import com.alex.common.validator.group.Insert;
import com.alex.common.validator.group.Update;
import com.alex.finance.accountRecordInfo.service.AccountRecordInfoService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * description:  restApi
 * author:       alex
 * createDate:   2023-04-08 16:27:39
 * version:      1.0.0
 */
@Tag(name = "相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/account-record-info")
public class AccountRecordInfoController {

    private final AccountRecordInfoService accountRecordInfoService;
    @Operation(summary = "获取分页", description = "获取分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "accountRecordInfoVo")}
    )
    public Result<Page<AccountRecordInfoVo>> getPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                                     @RequestParam(value = "pageSize", required = false) Long pageSize,
                                                     @RequestBody(required = false) AccountRecordInfoVo accountRecordInfoVo) {
        return Result.success(accountRecordInfoService.getPage(pageNum, pageSize, accountRecordInfoVo));
    }
    @Operation(summary = "获取详情", description = "获取详情")
    @GetMapping
    public Result<AccountRecordInfoVo> query(@RequestParam(value = "id") String id) {
        return Result.success(accountRecordInfoService.queryAccountRecordInfo(id));
    }

    @AvoidRepeatableCommit
    @Operation(summary = "新增", description = "新增")
    @PostMapping
    public Result<Boolean> add(@Validated({Insert.class}) @RequestBody AccountRecordInfoVo accountRecordInfoVo) {
        return Result.success(accountRecordInfoService.addAccountRecordInfo(accountRecordInfoVo));
    }
    @Operation(summary = "修改", description = "修改")
    @PutMapping
    public Result<Boolean> update(@Validated({Update.class}) @RequestBody AccountRecordInfoVo accountRecordInfoVo) {
        return Result.success(accountRecordInfoService.updateAccountRecordInfo(accountRecordInfoVo));
    }
    @Operation(summary = "刪除", description = "刪除")
    @DeleteMapping
    public Result<Boolean> delete(@RequestParam("ids") String ids) {
        return Result.success(accountRecordInfoService.deleteAccountRecordInfo(ids));
    }
    @Operation(summary = "获取消息提醒信息", description = "获取消息提醒信息")
    @GetMapping(value = "queryRemindRecordInfo")
    @Parameters({
            @Parameter(description = "间距日期", name = "difDays")}
    )
    public Result<List<AccountCountInfoVo>> queryRemindRecordInfo(@RequestParam(value = "difDays", required = false) Integer difDays) {
        return Result.success(accountRecordInfoService.queryRemindRecordInfo(difDays));
    }
}
