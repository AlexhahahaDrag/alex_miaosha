package com.alex.finance.receiptCompare.controller;

import com.alex.api.finance.receiptCompare.query.MarketCardReq;
import com.alex.api.finance.receiptCompare.vo.MarketCardTxnVo;
import com.alex.api.finance.receiptCompare.vo.MarketCardVo;
import com.alex.base.common.Result;
import com.alex.common.annotations.AvoidRepeatableCommit;
import com.alex.finance.receiptCompare.service.ReceiptMarketCardService;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Api(value = "小票比价-超市购物卡", tags = {"小票比价"})
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/receipt-market-card")
public class ReceiptMarketCardController {

    private final ReceiptMarketCardService cardService;

    @ApiOperationSupport(order = 10, author = "alex")
    @ApiOperation(value = "超市购物卡列表", response = Result.class)
    @GetMapping(value = "/list")
    public Result<List<MarketCardVo>> list(@RequestParam(value = "keyword", required = false) String keyword) {
        return Result.success(cardService.listCards(keyword));
    }

    @AvoidRepeatableCommit
    @ApiOperationSupport(order = 20, author = "alex")
    @ApiOperation(value = "新建超市卡/现金超市", response = Result.class)
    @PostMapping
    public Result<MarketCardVo> create(@RequestBody MarketCardReq req) {
        return Result.success(cardService.createCard(req));
    }

    @AvoidRepeatableCommit
    @ApiOperationSupport(order = 30, author = "alex")
    @ApiOperation(value = "超市卡充值", response = Result.class)
    @PostMapping(value = "/recharge")
    public Result<MarketCardVo> recharge(@RequestParam("cardId") Long cardId, @RequestBody MarketCardReq req) {
        return Result.success(cardService.recharge(cardId, req));
    }

    @AvoidRepeatableCommit
    @ApiOperationSupport(order = 40, author = "alex")
    @ApiOperation(value = "超市卡余额手工校正", response = Result.class)
    @PostMapping(value = "/adjust")
    public Result<MarketCardVo> adjust(@RequestParam("cardId") Long cardId, @RequestBody MarketCardReq req) {
        return Result.success(cardService.adjust(cardId, req));
    }

    @ApiOperationSupport(order = 50, author = "alex")
    @ApiOperation(value = "超市卡流水", response = Result.class)
    @GetMapping(value = "/{id}/txns")
    public Result<List<MarketCardTxnVo>> txns(@PathVariable("id") Long id) {
        return Result.success(cardService.listTxns(id));
    }
}
