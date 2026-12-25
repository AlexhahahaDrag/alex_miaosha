package com.alex.finance.finance.controller;

import com.alex.common.annotations.rate.LimitType;
import com.alex.common.annotations.rate.RateLimiter;
import com.alex.api.finance.vo.finance.FinanceInfoVo;
import com.alex.api.finance.vo.finance.FinanceSummaryVo;
import com.alex.base.common.Result;
import com.alex.common.annotations.AvoidRepeatableCommit;
import com.alex.common.validator.group.Insert;
import com.alex.common.validator.group.Update;
import com.alex.finance.finance.entity.FinanceInfo;
import com.alex.finance.finance.service.FinanceInfoService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

/**
 * description: 财务信息表restApi
 * author: majf
 * createDate: 2022-10-10 18:02:03
 * version: 1.0.0
 */
@Tag(name = "财务信息表相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/finance-info")
public class FinanceInfoController {

    private final FinanceInfoService financeInfoService;
    private final com.alex.finance.finance.service.UniversalFinanceAiService universalFinanceAiService;
    @Operation(summary = "AI 智能记账文本多场景解析", description = "支持自然语言日常收支、购物小票明细及预付卡储值扣款流水自动抽取")
    @RateLimiter(limitType = LimitType.USER, count = 10, time = 60, message = "AI记账文本解析过于频繁，请稍后再试")
    @PostMapping(value = "/ai-parse")
    public Result<com.alex.api.finance.vo.finance.UniversalFinanceAiParseVo> aiParse(
            @Validated @RequestBody com.alex.api.finance.vo.finance.UniversalFinanceAiParseReq req) {
        return Result.success(universalFinanceAiService.parseLedger(req));
    }
    @Operation(summary = "AI 智能记账流式解析 (SSE 多阶段推送)", description = "通过 SSE 分阶段推送分析进度：场景识别 -> 金额提取 -> 明细拆解 -> 资产实体匹配 -> 完成")
    @RateLimiter(limitType = LimitType.USER, count = 6, time = 60, message = "AI流式记账请求过于频繁，请稍后再试")
    @PostMapping(value = "/ai-parse-stream", produces = "text/event-stream")
    public SseEmitter aiParseStream(
            @Validated @RequestBody com.alex.api.finance.vo.finance.UniversalFinanceAiParseReq req) {
        return universalFinanceAiService.parseLedgerStream(req);
    }
    @Operation(summary = "获取财务信息表分页", description = "获取财务信息表分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "financeInfoVo")}
    )
    public Result<Page<FinanceInfoVo>> getPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                               @RequestParam(value = "pageSize", required = false) Long pageSize,
                                               @RequestBody(required = false) FinanceInfoVo financeInfoVo) {
        return Result.success(financeInfoService.getPage(pageNum, pageSize, financeInfoVo));
    }
    @Operation(summary = "获取财务信息多维统计汇总", description = "获取财务信息多维统计汇总")
    @PostMapping(value = "/summary")
    @Parameters({
            @Parameter(description = "查询条件", name = "financeInfoVo")}
    )
    public Result<FinanceSummaryVo> getSummary(@RequestBody(required = false) FinanceInfoVo financeInfoVo) {
        return Result.success(financeInfoService.getFinanceSummary(financeInfoVo));
    }
    @Operation(summary = "获取财务信息表列表", description = "获取财务信息表列表")
    @PostMapping(value = "/list")
    @Parameters({
            @Parameter(description = "查询条件", name = "financeInfoVo")}
    )
    public Result<List<FinanceInfoVo>> getList(@RequestBody FinanceInfoVo financeInfoVo) {
        return Result.success(financeInfoService.getList(financeInfoVo));
    }
    @Operation(summary = "获取财务信息表详情", description = "获取财务信息表详情")
    @GetMapping
    public Result<FinanceInfoVo> query(@RequestParam(value = "id") String id) {
        return Result.success(financeInfoService.queryFinanceInfo(id));
    }

    @AvoidRepeatableCommit
    @Operation(summary = "新增财务信息表", description = "新增财务信息表")
    @PostMapping
    public Result<FinanceInfo> add(@Validated({Insert.class}) @RequestBody FinanceInfoVo financeInfoVo) {
        return Result.success(financeInfoService.addFinanceInfo(financeInfoVo));
    }
    @Operation(summary = "修改财务信息表", description = "修改财务信息表")
    @PutMapping
    public Result<FinanceInfo> update(@Validated({Update.class}) @RequestBody FinanceInfoVo financeInfoVo) {
        return Result.success(financeInfoService.updateFinanceInfo(financeInfoVo));
    }
    @Operation(summary = "刪除财务信息表", description = "刪除财务信息表")
    @DeleteMapping
    public Result<Boolean> delete(@RequestParam("ids") String ids) {
        return Result.success(financeInfoService.deleteFinanceInfo(ids));
    }
    @PostMapping(value = "/importFinance")
    @Operation(summary = "导入财务信息表", description = "导入财务信息表")
    public Result<Boolean> importFinance(@RequestPart("file") MultipartFile file) {
        return Result.success(financeInfoService.importFinance(file));
    }
}

