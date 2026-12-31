package com.alex.finance.receiptCompare.controller;

import com.alex.api.finance.receiptCompare.query.ReceiptQuery;
import com.alex.api.finance.receiptCompare.query.ReceiptUpdateReq;
import com.alex.api.finance.receiptCompare.vo.MonthlyStatVo;
import com.alex.api.finance.receiptCompare.vo.ReceiptDetailVo;
import com.alex.api.finance.receiptCompare.vo.ReceiptInfoVo;
import com.alex.api.finance.receiptCompare.vo.ReceiptPendingSummaryVo;
import com.alex.base.common.Result;
import com.alex.common.annotations.AvoidRepeatableCommit;
import com.alex.finance.receiptCompare.service.ReceiptService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@ApiSort(140)
@Api(value = "小票比价", tags = {"小票比价"})
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/receipt")
public class ReceiptController {

    private final ReceiptService receiptService;

    @AvoidRepeatableCommit
    @ApiOperationSupport(order = 10, author = "alex")
    @ApiOperation(value = "上传小票/价签照片并识别入库", response = Result.class)
    @PostMapping(value = "/upload")
    public Result<ReceiptDetailVo> upload(@RequestParam("file") MultipartFile file,
                                          @RequestParam(value = "receiptType", required = false) String receiptType,
                                          @RequestParam(value = "marketCardId", required = false) Long marketCardId) {
        return Result.success(receiptService.upload(file, receiptType, marketCardId));
    }

    @ApiOperationSupport(order = 20, author = "alex")
    @ApiOperation(value = "小票分页查询", response = Result.class)
    @PostMapping(value = "/page")
    public Result<Page<ReceiptInfoVo>> getPage(
            @RequestParam(value = "pageNum", required = false) Long pageNum,
            @RequestParam(value = "pageSize", required = false) Long pageSize,
            @RequestBody(required = false) ReceiptQuery query) {
        return Result.success(receiptService.getPage(pageNum, pageSize, query));
    }

    @ApiOperationSupport(order = 30, author = "alex")
    @ApiOperation(value = "小票详情（含明细与原图签名直链）", response = Result.class)
    @GetMapping(value = "/{id}")
    public Result<ReceiptDetailVo> getDetail(@PathVariable("id") Long id) {
        return Result.success(receiptService.getDetail(id));
    }

    @ApiOperationSupport(order = 40, author = "alex")
    @ApiOperation(value = "小票纠错/绑定超市/补扣", response = Result.class)
    @PutMapping(value = "/{id}")
    public Result<ReceiptDetailVo> update(@PathVariable("id") Long id,
                                          @RequestBody ReceiptUpdateReq req) {
        return Result.success(receiptService.update(id, req));
    }

    @ApiOperationSupport(order = 50, author = "alex")
    @ApiOperation(value = "作废删除小票（已扣卡自动冲正）", response = Result.class)
    @DeleteMapping(value = "/{id}")
    public Result<Boolean> delete(@PathVariable("id") Long id) {
        return Result.success(receiptService.delete(id));
    }

    @ApiOperationSupport(order = 60, author = "alex")
    @ApiOperation(value = "月度超市消费汇总", response = Result.class)
    @GetMapping(value = "/stats/monthly")
    public Result<List<MonthlyStatVo>> statsMonthly(
            @RequestParam(value = "startTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(value = "endTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        return Result.success(receiptService.statsMonthly(startTime, endTime));
    }

    @ApiOperationSupport(order = 70, author = "alex")
    @ApiOperation(value = "待处理小票与待归一明细汇总", response = Result.class)
    @GetMapping(value = "/pending-summary")
    public Result<ReceiptPendingSummaryVo> pendingSummary() {
        return Result.success(receiptService.pendingSummary());
    }
}
