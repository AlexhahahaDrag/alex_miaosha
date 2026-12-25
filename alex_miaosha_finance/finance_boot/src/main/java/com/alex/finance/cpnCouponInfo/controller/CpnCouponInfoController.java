package com.alex.finance.cpnCouponInfo.controller;

import com.alex.common.annotations.rate.LimitType;
import com.alex.common.annotations.rate.RateLimiter;
import com.alex.api.finance.cpnCouponInfo.vo.CpnCouponInfoVo;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;
import com.alex.common.annotations.AvoidRepeatableCommit;
import com.alex.common.annotations.LogRestRequest;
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
import com.alex.finance.cpnCouponInfo.service.CpnCouponInfoService;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;

/**
 * 消费券信息表 控制器
 * 
 * @author alex
 * @since 2025-12-17 17:54:42
 * @version 1.0.0
 */
@Tag(name = "消费券信息表相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/cpn-coupon-info")
public class CpnCouponInfoController {

    /**
     * 消费券信息表 服务
     */
    private final CpnCouponInfoService cpnCouponInfoService;

    /**
     * 分页查询消费券信息表
     * 
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param cpnCouponInfoVo 查询条件
     * @return 分页结果
     */
    @LogRestRequest(apiName = "获取消费券信息表分页")
    @Operation(summary = "获取消费券信息表分页", description = "分页查询消费券信息表列表")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum", example = "1"),
            @Parameter(description = "每页大小", name = "pageSize", example = "10"),
            @Parameter(description = "查询条件", name = "cpnCouponInfoVo")}
    )
    public Result<Page<CpnCouponInfoVo>> getPage(@RequestParam(value = "pageNum", required = false, defaultValue = "1") Long pageNum,
                                                  @RequestParam(value = "pageSize", required = false, defaultValue = "10") Long pageSize,
                                                  @RequestBody(required = false) CpnCouponInfoVo cpnCouponInfoVo) {
        return Result.success(cpnCouponInfoService.getPage(pageNum, pageSize, cpnCouponInfoVo));
    }

    /**
     * 根据 ID查询消费券信息表详情
     * 
     * @param id 主键 ID
     * @return 消费券信息表详情
     */
    @LogRestRequest(apiName = "获取消费券信息表详情")
    @Operation(summary = "获取消费券信息表详情", description = "根据ID 查询消费券信息表详细信息")
    @GetMapping
    @Parameter(description = "主键 ID", name = "id", required = true)
    public Result<CpnCouponInfoVo> query(@RequestParam Long id) {
        return Result.success(cpnCouponInfoService.queryCpnCouponInfo(id));
    }

    /**
     * 新增消费券信息表
     * 
     * @param cpnCouponInfoVo 消费券信息表信息
     * @return 操作结果
     */
    @LogRestRequest(apiName = "新增消费券信息表")
    @AvoidRepeatableCommit
    @Operation(summary = "新增消费券信息表", description = "创建新的消费券信息表记录")
    @PostMapping
    public Result<Boolean> add(@Validated({Insert.class}) @RequestBody CpnCouponInfoVo cpnCouponInfoVo) {
        return Result.success(cpnCouponInfoService.addCpnCouponInfo(cpnCouponInfoVo));
    }

    /**
     * 修改消费券信息表
     * 
     * @param cpnCouponInfoVo 消费券信息表信息
     * @return 操作结果
     */
    @LogRestRequest(apiName = "修改消费券信息表")
    @Operation(summary = "修改消费券信息表", description = "更新消费券信息表信息")
    @PutMapping
    public Result<Boolean> update(@Validated({Update.class}) @RequestBody CpnCouponInfoVo cpnCouponInfoVo) {
        return Result.success(cpnCouponInfoService.updateCpnCouponInfo(cpnCouponInfoVo));
    }

    /**
     * 删除消费券信息表
     * 
     * @param ids 主键ID列表，多个ID用逗号分隔
     * @return 操作结果
     */
    @LogRestRequest(apiName = "删除消费券信息表")
    @Operation(summary = "删除消费券信息表", description = "根据ID 列表批量删除消费券信息表")
    @DeleteMapping
    @Parameter(description = "主键ID列表，多个ID用逗号分隔", name = "ids", required = true, example = "1,2,3")
    public Result<Boolean> delete(@RequestParam String ids) {
        return Result.success(cpnCouponInfoService.deleteCpnCouponInfo(ids));
    }

    /**
     * 导入消费券信息表
     * 
     * @param file 上传的 Excel文件
     * @return 操作结果
     * @throws Exception 异常
     */
    @LogRestRequest(apiName = "导入消费券信息表")
    @Operation(summary = "导入消费券信息表", description = "通过Excel 文件导入消费券信息表")
    @PostMapping(value = "/import")
    @Parameter(description = "Excel 文件", name = "file", required = true)
    public Result<Boolean> importCpnCouponInfo(@RequestPart("file") MultipartFile file) {
        return Result.success(cpnCouponInfoService.importCpnCouponInfo(file));
    }

    /**
     * 下载消费券信息表导入模版
     * 
     * @param response HTTP 响应对象
     * @throws Exception 异常
     */
    @LogRestRequest(apiName = "下载消费券信息表导入模版")
    @Operation(summary = "下载消费券信息表导入模版", description = "下载消费券信息表Excel 导入模版文件")
    @GetMapping(value = "/template")
    public void downloadTemplate(HttpServletResponse response) {
        cpnCouponInfoService.downloadTemplate(response);
    }

    /**
     * 优惠券 AI 智能策划
     *
     * @param req 策划参数
     * @return 策划方案
     */
    @LogRestRequest(apiName = "优惠券AI智能策划")
    @Operation(summary = "优惠券AI智能策划", description = "根据预算与营销目标AI生成优惠券策略方案")
    @RateLimiter(limitType = LimitType.USER, count = 5, time = 60, message = "消费券AI策划生成过于频繁，请稍后再试")
    @PostMapping(value = "/ai-plan")
    public Result<com.alex.api.finance.cpnCouponInfo.vo.CpnCouponAiPlanVo> aiPlan(@RequestBody com.alex.api.finance.cpnCouponInfo.vo.CpnCouponAiPlanReq req) {
        return Result.success(cpnCouponInfoService.generateAiPlan(req));
    }
}
