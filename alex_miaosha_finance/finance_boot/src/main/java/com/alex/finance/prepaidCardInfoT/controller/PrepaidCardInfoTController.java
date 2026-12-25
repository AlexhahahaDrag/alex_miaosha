package com.alex.finance.prepaidCardInfoT.controller;

import com.alex.api.finance.prepaidCardInfoT.vo.PrepaidCardConsumeVo;
import com.alex.api.finance.prepaidCardInfoT.vo.PrepaidCardInfoTVo;
import com.alex.finance.prepaidCardInfoT.service.PrepaidCardInfoTService;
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
import com.alex.api.finance.prepaidCardInfoT.vo.PrepaidDashboardOverviewVo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * @description:  消费卡信息表restApi
 * @author:       alex
 * @createDate:   2025-04-30 08:21:48
 * @version:      1.0.0
 */
@Tag(name = "消费卡信息表相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/prepaid-card-info-t")
public class PrepaidCardInfoTController {

    private static final Logger log = LoggerFactory.getLogger(PrepaidCardInfoTController.class);

    private final PrepaidCardInfoTService prepaidCardInfoTService;
    @Operation(summary = "获取消费卡信息表分页", description = "获取消费卡信息表分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "prepaidCardInfoTVo")}
    )
    public Result<Page<PrepaidCardInfoTVo>> getPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                             @RequestParam(value = "pageSize", required = false) Long pageSize,
                                             @RequestBody(required = false) PrepaidCardInfoTVo prepaidCardInfoTVo) {
        return Result.success(prepaidCardInfoTService.getPage(pageNum, pageSize, prepaidCardInfoTVo));
    }
    @Operation(summary = "获取消费卡信列表", description = "获取消费卡信列表")
    @PostMapping(value = "/list")
    @Parameters({
            @Parameter(description = "查询条件", name = "prepaidCardInfoTVo")}
    )
    public Result<List<PrepaidCardInfoTVo>> getList(@RequestBody(required = false) PrepaidCardInfoTVo prepaidCardInfoTVo) {
        return Result.success(prepaidCardInfoTService.getList(prepaidCardInfoTVo));
    }
    @Operation(summary = "获取消费卡信息表详情", description = "获取消费卡信息表详情")
    @GetMapping
    public Result<PrepaidCardInfoTVo> query(@RequestParam(value = "id") Long id) {
        return Result.success(prepaidCardInfoTService.queryPrepaidCardInfoT(id));
    }

    @AvoidRepeatableCommit
    @Operation(summary = "新增消费卡信息表", description = "新增消费卡信息表")
    @PostMapping
    public Result<PrepaidCardInfoTVo> add(@Validated({Insert.class}) @RequestBody PrepaidCardInfoTVo prepaidCardInfoTVo) {
        return Result.success(prepaidCardInfoTService.addPrepaidCardInfoT(prepaidCardInfoTVo));
    }
    @Operation(summary = "修改消费卡信息表", description = "修改消费卡信息表")
    @PutMapping
    public Result<Boolean> update(@Validated({Update.class}) @RequestBody PrepaidCardInfoTVo prepaidCardInfoTVo) {
        return Result.success(prepaidCardInfoTService.updatePrepaidCardInfoT(prepaidCardInfoTVo));
    }
    @Operation(summary = "刪除消费卡信息表", description = "刪除消费卡信息表")
    @DeleteMapping
    public Result<Boolean> delete(@RequestParam("ids") String ids) {
        return Result.success(prepaidCardInfoTService.deletePrepaidCardInfoT(ids));
    }
    @Operation(summary = "消费/充值金额", description = "消费/充值金额", tags = {"消费卡信息表相关接口"})
    @PostMapping(value = "consumeAndRecharge")
    @Parameters({
            @Parameter(description = "消费/充值信息", name = "prepaidCardConsumeVo", required = true)
    })
    public Result<Boolean> consumeAndRecharge(@RequestBody @Validated PrepaidCardConsumeVo prepaidCardConsumeVo) {
        try {
            if (prepaidCardConsumeVo == null) {
                log.warn("消费/充值请求参数为空");
                return Result.error("400", "请求参数不能为空");
            }
            
            // 检查必要字段
            if (prepaidCardConsumeVo.getType() == null || prepaidCardConsumeVo.getType().trim().isEmpty()) {
                log.warn("消费/充值类型为空");
                return Result.error("400", "消费/充值类型不能为空");
            }
            
            Boolean result = prepaidCardInfoTService.consumeAndRecharge(prepaidCardConsumeVo);
            return Result.success(result != null ? result : false);
        } catch (Exception e) {
            log.error("消费/充值操作时发生异常: {}", e.getMessage(), e);
            return Result.error("500", "消费/充值操作失败: " + e.getMessage());
        }
    }
    @Operation(summary = "仪表盘总览", description = "返回总卡数、总余额、本月消费与充值及环比", tags = {"消费卡信息表相关接口"})
    @GetMapping(value = "/dashboard/overview")
    @Parameters({
            @Parameter(description = "用户ID", name = "userId", required = false)
    })
    public Result<PrepaidDashboardOverviewVo> dashboard(@RequestParam(value = "userId", required = false) Long userId) {
        try {
            PrepaidDashboardOverviewVo result = prepaidCardInfoTService.dashboardOverview(userId);
            if (result == null) {
                // 如果返回null，创建一个默认的空结果
                result = new PrepaidDashboardOverviewVo()
                        .setTotalCards(0)
                        .setTotalCardsMoM(0)
                        .setTotalBalance(java.math.BigDecimal.ZERO)
                        .setTotalBalanceMoM(java.math.BigDecimal.ZERO)
                        .setMonthExpense(java.math.BigDecimal.ZERO)
                        .setMonthExpenseMoM(java.math.BigDecimal.ZERO)
                        .setMonthRecharge(java.math.BigDecimal.ZERO)
                        .setMonthRechargeMoM(java.math.BigDecimal.ZERO);
            }
            return Result.success(result);
        } catch (Exception e) {
            // 记录异常日志
            log.error("获取仪表盘总览数据时发生异常: {}", e.getMessage(), e);
            // 返回默认的空结果而不是抛出异常
            PrepaidDashboardOverviewVo defaultResult = new PrepaidDashboardOverviewVo()
                    .setTotalCards(0)
                    .setTotalCardsMoM(0)
                    .setTotalBalance(java.math.BigDecimal.ZERO)
                    .setTotalBalanceMoM(java.math.BigDecimal.ZERO)
                    .setMonthExpense(java.math.BigDecimal.ZERO)
                    .setMonthExpenseMoM(java.math.BigDecimal.ZERO)
                    .setMonthRecharge(java.math.BigDecimal.ZERO)
                    .setMonthRechargeMoM(java.math.BigDecimal.ZERO);
            return Result.success(defaultResult);
        }
    }
}
