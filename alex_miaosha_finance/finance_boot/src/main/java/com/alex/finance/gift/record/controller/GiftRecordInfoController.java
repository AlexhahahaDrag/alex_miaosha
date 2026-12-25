package com.alex.finance.gift.record.controller;

import com.alex.common.annotations.rate.LimitType;
import com.alex.common.annotations.rate.RateLimiter;
import com.alex.api.finance.gift.record.query.GiftRecordQuery;
import com.alex.api.finance.gift.record.query.GiftRecordAiParseReq;
import com.alex.api.finance.gift.record.vo.GiftRecordAiParseVo;
import com.alex.api.finance.gift.record.vo.GiftRecordInfoVo;
import com.alex.api.finance.gift.record.vo.GiftRecordSummaryVo;
import com.alex.base.common.Result;
import com.alex.common.annotations.AvoidRepeatableCommit;
import com.alex.common.validator.group.Insert;
import com.alex.common.validator.group.Update;
import com.alex.finance.gift.record.service.GiftRecordInfoService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
@Tag(name = "礼金记录管理")
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/gift-record-info-t")
public class GiftRecordInfoController {

    private final GiftRecordInfoService giftRecordInfoService;
    @Operation(summary = "礼金记录分页查询")
    @PostMapping(value = "/page")
    public Result<Page<GiftRecordInfoVo>> getPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
            @RequestParam(value = "pageSize", required = false) Long pageSize,
            @RequestBody(required = false) GiftRecordQuery query) {
        return Result.success(giftRecordInfoService.getPage(pageNum, pageSize, query));
    }
    @Operation(summary = "礼金记录列表查询")
    @PostMapping(value = "/list")
    public Result<List<GiftRecordInfoVo>> getList(@RequestBody(required = false) GiftRecordQuery query) {
        return Result.success(giftRecordInfoService.getList(query));
    }
    @Operation(summary = "礼金汇总统计")
    @PostMapping(value = "/summary")
    public Result<GiftRecordSummaryVo> summary(@RequestBody(required = false) GiftRecordQuery query) {
        return Result.success(giftRecordInfoService.getSummary(query));
    }
    @Operation(summary = "礼金记录详情")
    @GetMapping
    public Result<GiftRecordInfoVo> query(@RequestParam(value = "id") Long id) {
        return Result.success(giftRecordInfoService.queryGiftRecordInfo(id));
    }

    @AvoidRepeatableCommit
    @Operation(summary = "新增礼金记录")
    @PostMapping
    public Result<GiftRecordInfoVo> add(
            @Validated({ Insert.class }) @RequestBody GiftRecordInfoVo giftRecordInfoVo) {
        return Result.success(giftRecordInfoService.addGiftRecordInfo(giftRecordInfoVo));
    }
    @Operation(summary = "修改礼金记录")
    @PutMapping
    public Result<Boolean> update(@Validated({ Update.class }) @RequestBody GiftRecordInfoVo giftRecordInfoVo) {
        return Result.success(giftRecordInfoService.updateGiftRecordInfo(giftRecordInfoVo));
    }
    @Operation(summary = "删除礼金记录")
    @DeleteMapping
    public Result<Boolean> delete(@RequestParam("ids") String ids) {
        return Result.success(giftRecordInfoService.deleteGiftRecordInfo(ids));
    }
    @Operation(summary = "查询待回礼金额")
    @GetMapping(value = "/pending-return-amount")
    public Result<BigDecimal> pendingReturnAmount(@RequestParam("receiveRecordId") Long receiveRecordId) {
        return Result.success(giftRecordInfoService.calculatePendingReturnAmount(receiveRecordId));
    }
    @Operation(summary = "标记已回礼")
    @PutMapping(value = "/mark-returned")
    public Result<Boolean> markReturned(@RequestParam("receiveRecordId") Long receiveRecordId) {
        return Result.success(giftRecordInfoService.markReturned(receiveRecordId));
    }
    @Operation(summary = "AI 自然语言快速记账解析")
    @PostMapping(value = "/ai-parse")
    public Result<GiftRecordAiParseVo> aiParse(@Validated @RequestBody GiftRecordAiParseReq req) {
        return Result.success(giftRecordInfoService.aiParse(req));
    }
    @Operation(summary = "导出礼金记录")
    @RateLimiter(limitType = LimitType.USER, count = 3, time = 60, message = "礼尚往来流水导出过于频繁，请稍后再试")
    @PostMapping(value = "/export")
    public void export(@RequestBody(required = false) GiftRecordQuery query,
            jakarta.servlet.http.HttpServletResponse response) {
        // HTTP 契约兜底：先声明附件下载头，前端按 Content-Disposition 解析文件名；
        // 服务层写出 Excel 时会用带时间戳的具体文件名覆盖此默认值
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=gift_record_info.xlsx");
        giftRecordInfoService.exportGiftRecordInfo(query, response);
    }
}
