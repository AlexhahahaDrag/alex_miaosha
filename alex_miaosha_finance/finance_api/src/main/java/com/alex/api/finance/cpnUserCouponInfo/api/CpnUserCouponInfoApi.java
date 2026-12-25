package com.alex.api.finance.cpnUserCouponInfo.api;

import com.alex.base.common.Result;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;
import com.alex.api.finance.cpnUserCouponInfo.vo.CpnUserCouponInfoVo;
import com.alex.api.finance.cpnUserCouponInfo.vo.CpnUserCouponRedeemReq;

/**
 * @description:  用户消费券库存表 (按数量核销)控制器 api
 * @author:       alex
 * @createDate:   2025-12-17 17:55:32
 * @version:      1.0.0
 */
@Component
@RequestMapping("${api.version:/api/v1}/cpn-user-coupon-info")
// @FeignClient(name = "alex-oss-${spring.profiles.active:dev}", configuration = FeignConfig.class)
public interface CpnUserCouponInfoApi {
    @Operation(summary = "获取用户消费券库存表 (按数量核销)分页", description = "获取用户消费券库存表 (按数量核销)分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "cpnUserCouponInfoVo")}
    )
    Result<Page<CpnUserCouponInfoVo>> getCpnUserCouponInfoPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                            @RequestParam(value = "pageSize", required = false) Long pageSize,
                                            @RequestBody(required = false) CpnUserCouponInfoVo cpnUserCouponInfoVo);
    @Operation(summary = "获取用户消费券库存表 (按数量核销)详情", description = "获取用户消费券库存表 (按数量核销)详情")
    @GetMapping
    Result<CpnUserCouponInfoVo> queryCpnUserCouponInfo(@RequestParam(value = "id") String id);
    @Operation(summary = "新增用户消费券库存表 (按数量核销)", description = "新增用户消费券库存表 (按数量核销)")
    @PostMapping
    Result<Boolean> addCpnUserCouponInfo(@RequestBody CpnUserCouponInfoVo cpnUserCouponInfoVo);
    @Operation(summary = "消费券核销数量（按数量核销）", description = "按 userId + couponId 进行数量核销，同时写入核销历史记录")
    @PostMapping("/redeem")
    Result<Boolean> redeem(@RequestBody CpnUserCouponRedeemReq req);
    @Operation(summary = "取消核销（按数量核销）", description = "根据 userCouponId 取消核销，同时写入取消核销历史记录")
    @PostMapping("/redeem/cancel")
    Result<Boolean> cancelRedeem(@RequestBody CpnUserCouponRedeemReq req);
    @Operation(summary = "修改用户消费券库存表 (按数量核销)", description = "修改用户消费券库存表 (按数量核销)")
    @PutMapping
    Result<Boolean> updateCpnUserCouponInfo(@RequestBody CpnUserCouponInfoVo cpnUserCouponInfoVo);
    @Operation(summary = "刪除用户消费券库存表 (按数量核销)", description = "刪除用户消费券库存表 (按数量核销)")
    @DeleteMapping
    Result<Boolean> deleteCpnUserCouponInfo(@RequestParam("ids") String ids);
}
