package com.alex.api.finance.cpnCouponInfo.api;

import com.alex.base.common.Result;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;
import com.alex.api.finance.cpnCouponInfo.vo.CpnCouponInfoVo;

/**
 * @description:  消费券信息表控制器 api
 * @author:       alex
 * @createDate:   2025-12-17 17:54:42
 * @version:      1.0.0
 */
@Component
@RequestMapping("${api.version:/api/v1}/cpn-coupon-info")
// @FeignClient(name = "alex-oss-${spring.profiles.active:dev}", configuration = FeignConfig.class)
public interface CpnCouponInfoApi {
    @Operation(summary = "获取消费券信息表分页", description = "获取消费券信息表分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "cpnCouponInfoVo")}
    )
    Result<Page<CpnCouponInfoVo>> getCpnCouponInfoPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                            @RequestParam(value = "pageSize", required = false) Long pageSize,
                                            @RequestBody(required = false) CpnCouponInfoVo cpnCouponInfoVo);
    @Operation(summary = "获取消费券信息表详情", description = "获取消费券信息表详情")
    @GetMapping
    Result<CpnCouponInfoVo> queryCpnCouponInfo(@RequestParam(value = "id") String id);
    @Operation(summary = "新增消费券信息表", description = "新增消费券信息表")
    @PostMapping
    Result<Boolean> addCpnCouponInfo(@RequestBody CpnCouponInfoVo cpnCouponInfoVo);
    @Operation(summary = "修改消费券信息表", description = "修改消费券信息表")
    @PutMapping
    Result<Boolean> updateCpnCouponInfo(@RequestBody CpnCouponInfoVo cpnCouponInfoVo);
    @Operation(summary = "刪除消费券信息表", description = "刪除消费券信息表")
    @DeleteMapping
    Result<Boolean> deleteCpnCouponInfo(@RequestParam("ids") String ids);
}
