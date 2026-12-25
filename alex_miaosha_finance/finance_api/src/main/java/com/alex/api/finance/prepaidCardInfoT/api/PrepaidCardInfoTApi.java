package com.alex.api.finance.prepaidCardInfoT.api;

import com.alex.api.finance.prepaidCardInfoT.vo.PrepaidCardInfoTVo;
import com.alex.base.common.Result;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

/**
 * description:  消费卡信息表controller
 * author:       alex
 * createDate:   2025-04-30 08:21:48
 * version:      1.0.0
 */
@Component
@RequestMapping("${api.version:/api/v1}/prepaid-card-info-t")
// @FeignClient(name = "alex-oss-${spring.profiles.active:dev}", configuration = FeignConfig.class)
public interface PrepaidCardInfoTApi {
    @Operation(summary = "获取消费卡信息表分页", description = "获取消费卡信息表分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "prepaidCardInfoTVo")}
    )
    Result<Page<PrepaidCardInfoTVo>> getPrepaidCardInfoTPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                                             @RequestParam(value = "pageSize", required = false) Long pageSize,
                                                             @RequestBody(required = false) PrepaidCardInfoTVo prepaidCardInfoTVo);
    @Operation(summary = "获取消费卡信息表详情", description = "获取消费卡信息表详情")
    @GetMapping
    Result<PrepaidCardInfoTVo> queryPrepaidCardInfoT(@RequestParam(value = "id") String id);
    @Operation(summary = "新增消费卡信息表", description = "新增消费卡信息表")
    @PostMapping
    Result<Boolean> addPrepaidCardInfoT(@RequestBody PrepaidCardInfoTVo prepaidCardInfoTVo);
    @Operation(summary = "修改消费卡信息表", description = "修改消费卡信息表")
    @PutMapping
    Result<Boolean> updatePrepaidCardInfoT(@RequestBody PrepaidCardInfoTVo prepaidCardInfoTVo);
    @Operation(summary = "刪除消费卡信息表", description = "刪除消费卡信息表")
    @DeleteMapping
    Result<Boolean> deletePrepaidCardInfoT(@RequestParam("ids") String ids);
}
