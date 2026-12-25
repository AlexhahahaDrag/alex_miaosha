package com.alex.api.finance.prepaidConsumeRecordT.api;

import com.alex.base.common.Result;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;
import com.alex.api.finance.prepaidConsumeRecordT.vo.PrepaidConsumeRecordTVo;

/**
 * description:  消费卡交易记录表controller
 * author:       alex
 * createDate:   2025-04-30 08:21:48
 * version:      1.0.0
 */
@Component
@RequestMapping("${api.version:/api/v1}/prepaid-consume-record-t")
// @FeignClient(name = "alex-oss-${spring.profiles.active:dev}", configuration = FeignConfig.class)
public interface PrepaidConsumeRecordTApi {
    @Operation(summary = "获取消费卡交易记录表分页", description = "获取消费卡交易记录表分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "prepaidConsumeRecordTVo")}
    )
    Result<Page<PrepaidConsumeRecordTVo>> getPrepaidConsumeRecordTPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                                                       @RequestParam(value = "pageSize", required = false) Long pageSize,
                                                                       @RequestBody(required = false) PrepaidConsumeRecordTVo prepaidConsumeRecordTVo);
    @Operation(summary = "获取消费卡交易记录表详情", description = "获取消费卡交易记录表详情")
    @GetMapping
    Result<PrepaidConsumeRecordTVo> queryPrepaidConsumeRecordT(@RequestParam(value = "id") String id);
    @Operation(summary = "新增消费卡交易记录表", description = "新增消费卡交易记录表")
    @PostMapping
    Result<Boolean> addPrepaidConsumeRecordT(@RequestBody PrepaidConsumeRecordTVo prepaidConsumeRecordTVo);
    @Operation(summary = "修改消费卡交易记录表", description = "修改消费卡交易记录表")
    @PutMapping
    Result<Boolean> updatePrepaidConsumeRecordT(@RequestBody PrepaidConsumeRecordTVo prepaidConsumeRecordTVo);
    @Operation(summary = "刪除消费卡交易记录表", description = "刪除消费卡交易记录表")
    @DeleteMapping
    Result<Boolean> deletePrepaidConsumeRecordT(@RequestParam("ids") String ids);
}
