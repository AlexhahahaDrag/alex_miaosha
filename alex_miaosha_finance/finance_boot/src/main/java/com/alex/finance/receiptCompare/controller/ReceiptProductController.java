package com.alex.finance.receiptCompare.controller;

import com.alex.api.finance.receiptCompare.query.ProductQuery;
import com.alex.api.finance.receiptCompare.vo.BestPriceVo;
import com.alex.api.finance.receiptCompare.vo.PriceTrendPointVo;
import com.alex.api.finance.receiptCompare.vo.ProductVo;
import com.alex.base.common.Result;
import com.alex.finance.receiptCompare.service.ReceiptProductService;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Api(value = "小票比价-标准商品", tags = {"小票比价"})
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/receipt-product")
public class ReceiptProductController {

    private final ReceiptProductService productService;

    @ApiOperationSupport(order = 10, author = "alex")
    @ApiOperation(value = "标准商品搜索", response = Result.class)
    @GetMapping(value = "/search")
    public Result<List<ProductVo>> search(ProductQuery query) {
        return Result.success(productService.search(query));
    }

    @ApiOperationSupport(order = 20, author = "alex")
    @ApiOperation(value = "新建标准商品（人工确认归一时使用）", response = Result.class)
    @PostMapping
    public Result<ProductVo> create(@RequestBody ProductVo vo) {
        return Result.success(productService.createProduct(vo));
    }

    @ApiOperationSupport(order = 30, author = "alex")
    @ApiOperation(value = "商品历史价格走势", response = Result.class)
    @GetMapping(value = "/{id}/price-trend")
    public Result<List<PriceTrendPointVo>> priceTrend(@PathVariable("id") Long id) {
        return Result.success(productService.priceTrend(id));
    }

    @ApiOperationSupport(order = 40, author = "alex")
    @ApiOperation(value = "商品各超市最近价与最低价", response = Result.class)
    @GetMapping(value = "/{id}/best-price")
    public Result<List<BestPriceVo>> bestPrice(@PathVariable("id") Long id) {
        return Result.success(productService.bestPrice(id));
    }
}
