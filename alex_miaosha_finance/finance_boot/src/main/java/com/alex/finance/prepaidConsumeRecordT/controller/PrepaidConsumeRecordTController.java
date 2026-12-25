package com.alex.finance.prepaidConsumeRecordT.controller;

import com.alex.api.finance.prepaidConsumeRecordT.vo.PrepaidConsumeRecordTVo;
import com.alex.finance.prepaidConsumeRecordT.service.PrepaidConsumeRecordTService;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;
import com.alex.common.annotations.AvoidRepeatableCommit;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.alex.common.validator.group.Insert;
import com.alex.common.validator.group.Update;
import org.springframework.validation.annotation.Validated;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import com.alex.base.common.Result;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * @description:  消费卡交易记录表restApi
 * @author:       alex
 * @createDate:   2025-04-30 08:21:48
 * @version:      1.0.0
 */
@Tag(name = "消费卡交易记录表相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/prepaid-consume-record-t")
public class PrepaidConsumeRecordTController {

    private final PrepaidConsumeRecordTService prepaidConsumeRecordTService;
    @Operation(summary = "获取消费卡交易记录表分页", description = "获取消费卡交易记录表分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "prepaidConsumeRecordTVo")}
    )
    public Result<Page<PrepaidConsumeRecordTVo>> getPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                                         @RequestParam(value = "pageSize", required = false) Long pageSize,
                                                         @RequestBody(required = false) PrepaidConsumeRecordTVo prePaidConsumeRecordVo) {
        return Result.success(prepaidConsumeRecordTService.getPage(pageNum, pageSize, prePaidConsumeRecordVo));
    }
    @Operation(summary = "获取消费卡交易记录表详情", description = "获取消费卡交易记录表详情")
    @GetMapping
    public Result<PrepaidConsumeRecordTVo> query(@RequestParam(value = "id") Long id) {
        return Result.success(prepaidConsumeRecordTService.queryPrepaidConsumeRecordT(id));
    }

    @AvoidRepeatableCommit
    @Operation(summary = "新增消费卡交易记录表", description = "新增消费卡交易记录表")
    @PostMapping
    public Result<Boolean> add(@Validated({Insert.class}) @RequestBody PrepaidConsumeRecordTVo prepaidConsumeRecordTVo) {
        return Result.success(prepaidConsumeRecordTService.addPrepaidConsumeRecordT(prepaidConsumeRecordTVo));
    }
    @Operation(summary = "修改消费卡交易记录表", description = "修改消费卡交易记录表")
    @PutMapping
    public Result<Boolean> update(@Validated({Update.class}) @RequestBody PrepaidConsumeRecordTVo prepaidConsumeRecordTVo) {
        return Result.success(prepaidConsumeRecordTService.updatePrepaidConsumeRecordT(prepaidConsumeRecordTVo));
    }
    @Operation(summary = "刪除消费卡交易记录表", description = "刪除消费卡交易记录表")
    @DeleteMapping
    public Result<Boolean> delete(@RequestParam("ids") String ids) {
        return Result.success(prepaidConsumeRecordTService.deletePrepaidConsumeRecordT(ids));
    }
    @Operation(summary = "消费趋势（按天）", description = "返回区间内每日消费/充值聚合")
    @GetMapping(value = "/trend/day")
    @Parameters({
            @Parameter(description = "卡主键ID，可空代表查询所有卡", name = "cardId"),
            @Parameter(description = "开始日期(yyyy-MM-dd)", name = "startDate"),
            @Parameter(description = "结束日期(yyyy-MM-dd)", name = "endDate")
    })
    public Result<List<Map<String, Object>>> trendByDay(@RequestParam(value = "cardId", required = false) Long cardId,
                                                        @RequestParam("startDate") String startDate,
                                                        @RequestParam("endDate") String endDate) {
        LocalDate s = LocalDate.parse(startDate);
        LocalDate e = LocalDate.parse(endDate);
        return Result.success(prepaidConsumeRecordTService.aggregateTrendByDay(cardId, s, e));
    }
}
