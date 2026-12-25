package com.alex.api.finance.cpnRedemptionRecordInfo.api;

import com.alex.base.common.Result;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;
import com.alex.api.finance.cpnRedemptionRecordInfo.vo.CpnRedemptionRecordInfoVo;

/**
 * @description:  消费券核销记录表 (按数量核销)控制器 api
 * @author:       alex
 * @createDate:   2025-12-17 17:54:00
 * @version:      1.0.0
 */
@Component
@RequestMapping("${api.version:/api/v1}/cpn-redemption-record-info")
// @FeignClient(name = "alex-oss-${spring.profiles.active:dev}", configuration = FeignConfig.class)
public interface CpnRedemptionRecordInfoApi {
    @Operation(summary = "获取消费券核销记录表 (按数量核销)分页", description = "获取消费券核销记录表 (按数量核销)分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "cpnRedemptionRecordInfoVo")}
    )
    Result<Page<CpnRedemptionRecordInfoVo>> getCpnRedemptionRecordInfoPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                            @RequestParam(value = "pageSize", required = false) Long pageSize,
                                            @RequestBody(required = false) CpnRedemptionRecordInfoVo cpnRedemptionRecordInfoVo);
    @Operation(summary = "获取消费券核销记录表 (按数量核销)详情", description = "获取消费券核销记录表 (按数量核销)详情")
    @GetMapping
    Result<CpnRedemptionRecordInfoVo> queryCpnRedemptionRecordInfo(@RequestParam(value = "id") String id);
    @Operation(summary = "新增消费券核销记录表 (按数量核销)", description = "新增消费券核销记录表 (按数量核销)")
    @PostMapping
    Result<Boolean> addCpnRedemptionRecordInfo(@RequestBody CpnRedemptionRecordInfoVo cpnRedemptionRecordInfoVo);
    @Operation(summary = "修改消费券核销记录表 (按数量核销)", description = "修改消费券核销记录表 (按数量核销)")
    @PutMapping
    Result<Boolean> updateCpnRedemptionRecordInfo(@RequestBody CpnRedemptionRecordInfoVo cpnRedemptionRecordInfoVo);
    @Operation(summary = "刪除消费券核销记录表 (按数量核销)", description = "刪除消费券核销记录表 (按数量核销)")
    @DeleteMapping
    Result<Boolean> deleteCpnRedemptionRecordInfo(@RequestParam("ids") String ids);
}
