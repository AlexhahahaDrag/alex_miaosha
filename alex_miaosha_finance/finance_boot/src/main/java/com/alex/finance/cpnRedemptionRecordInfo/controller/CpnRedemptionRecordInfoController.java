package com.alex.finance.cpnRedemptionRecordInfo.controller;

import com.alex.api.finance.cpnRedemptionRecordInfo.vo.CpnRedemptionRecordInfoVo;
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
import com.alex.finance.cpnRedemptionRecordInfo.service.CpnRedemptionRecordInfoService;
import org.springframework.web.bind.annotation.RestController;

/**
 * 消费券核销记录表 (按数量核销) 控制器
 * 
 * @author alex
 * @since 2025-12-17 17:54:00
 * @version 1.0.0
 */
@Tag(name = "消费券核销记录表 (按数量核销)相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/cpn-redemption-record-info")
public class CpnRedemptionRecordInfoController {

    /**
     * 消费券核销记录表 (按数量核销) 服务
     */
    private final CpnRedemptionRecordInfoService cpnRedemptionRecordInfoService;

    /**
     * 分页查询消费券核销记录表 (按数量核销)
     * 
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param cpnRedemptionRecordInfoVo 查询条件
     * @return 分页结果
     */
    @LogRestRequest(apiName = "获取消费券核销记录表 (按数量核销)分页")
    @Operation(summary = "获取消费券核销记录表 (按数量核销)分页", description = "分页查询消费券核销记录表 (按数量核销)列表")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum", example = "1"),
            @Parameter(description = "每页大小", name = "pageSize", example = "10"),
            @Parameter(description = "查询条件", name = "cpnRedemptionRecordInfoVo")}
    )
    public Result<Page<CpnRedemptionRecordInfoVo>> getPage(@RequestParam(value = "pageNum", required = false, defaultValue = "1") Long pageNum,
                                                  @RequestParam(value = "pageSize", required = false, defaultValue = "10") Long pageSize,
                                                  @RequestBody(required = false) CpnRedemptionRecordInfoVo cpnRedemptionRecordInfoVo) {
        return Result.success(cpnRedemptionRecordInfoService.getPage(pageNum, pageSize, cpnRedemptionRecordInfoVo));
    }

    /**
     * 根据ID查询消费券核销记录表 (按数量核销)详情
     * 
     * @param id 主键ID
     * @return 消费券核销记录表 (按数量核销)详情
     */
    @LogRestRequest(apiName = "获取消费券核销记录表 (按数量核销)详情")
    @Operation(summary = "获取消费券核销记录表 (按数量核销)详情", description = "根据ID查询消费券核销记录表 (按数量核销)详细信息")
    @GetMapping(value = "/{id}")
    @Parameter(description = "主键ID", name = "id", required = true)
    public Result<CpnRedemptionRecordInfoVo> getById(@PathVariable Long id) {
        return Result.success(cpnRedemptionRecordInfoService.queryCpnRedemptionRecordInfo(id));
    }

    /**
     * 新增消费券核销记录表 (按数量核销)
     * 
     * @param cpnRedemptionRecordInfoVo 消费券核销记录表 (按数量核销)信息
     * @return 操作结果
     */
    @LogRestRequest(apiName = "新增消费券核销记录表 (按数量核销)")
    @AvoidRepeatableCommit
    @Operation(summary = "新增消费券核销记录表 (按数量核销)", description = "创建新的消费券核销记录表 (按数量核销)记录")
    @PostMapping
    public Result<Boolean> add(@Validated({Insert.class}) @RequestBody CpnRedemptionRecordInfoVo cpnRedemptionRecordInfoVo) {
        return Result.success(cpnRedemptionRecordInfoService.addCpnRedemptionRecordInfo(cpnRedemptionRecordInfoVo));
    }

    /**
     * 修改消费券核销记录表 (按数量核销)
     * 
     * @param cpnRedemptionRecordInfoVo 消费券核销记录表 (按数量核销)信息
     * @return 操作结果
     */
    @LogRestRequest(apiName = "修改消费券核销记录表 (按数量核销)")
    @Operation(summary = "修改消费券核销记录表 (按数量核销)", description = "更新消费券核销记录表 (按数量核销)信息")
    @PutMapping
    public Result<Boolean> update(@Validated({Update.class}) @RequestBody CpnRedemptionRecordInfoVo cpnRedemptionRecordInfoVo) {
        return Result.success(cpnRedemptionRecordInfoService.updateCpnRedemptionRecordInfo(cpnRedemptionRecordInfoVo));
    }

    /**
     * 删除消费券核销记录表 (按数量核销)
     * 
     * @param ids 主键ID列表，多个ID用逗号分隔
     * @return 操作结果
     */
    @LogRestRequest(apiName = "删除消费券核销记录表 (按数量核销)")
    @Operation(summary = "删除消费券核销记录表 (按数量核销)", description = "根据ID列表批量删除消费券核销记录表 (按数量核销)")
    @DeleteMapping
    @Parameter(description = "主键ID列表，多个ID用逗号分隔", name = "ids", required = true, example = "1,2,3")
    public Result<Boolean> delete(@RequestParam String ids) {
        return Result.success(cpnRedemptionRecordInfoService.deleteCpnRedemptionRecordInfo(ids));
    }
}
