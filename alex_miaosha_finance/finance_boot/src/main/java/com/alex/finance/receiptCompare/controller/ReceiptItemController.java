package com.alex.finance.receiptCompare.controller;

import com.alex.api.finance.receiptCompare.query.PendingConfirmReq;
import com.alex.api.finance.receiptCompare.vo.PendingItemVo;
import com.alex.base.common.Result;
import com.alex.finance.receiptCompare.service.ReceiptItemService;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Api(value = "小票比价-待归一明细", tags = {"小票比价"})
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/receipt-item")
public class ReceiptItemController {

    private final ReceiptItemService receiptItemService;

    @ApiOperationSupport(order = 10, author = "alex")
    @ApiOperation(value = "待归一明细列表", response = Result.class)
    @GetMapping(value = "/pending")
    public Result<List<PendingItemVo>> pending(@RequestParam(value = "limit", required = false) Integer limit) {
        return Result.success(receiptItemService.listPending(limit));
    }

    @ApiOperationSupport(order = 20, author = "alex")
    @ApiOperation(value = "确认归一或新建标准商品并沉淀别名", response = Result.class)
    @PostMapping(value = "/confirm")
    public Result<Integer> confirm(@RequestBody PendingConfirmReq req) {
        return Result.success(receiptItemService.confirm(req));
    }
}
