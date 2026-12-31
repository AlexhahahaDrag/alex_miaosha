package com.alex.finance.receiptCompare.service;

import com.alex.api.finance.receiptCompare.query.ProductQuery;
import com.alex.api.finance.receiptCompare.vo.BestPriceVo;
import com.alex.api.finance.receiptCompare.vo.PriceTrendPointVo;
import com.alex.api.finance.receiptCompare.vo.ProductVo;
import com.alex.finance.receiptCompare.entity.ReceiptProductInfo;

import java.util.List;

public interface ReceiptProductService {

    List<ProductVo> search(ProductQuery query);

    ProductVo createProduct(ProductVo vo);

    ReceiptProductInfo findByTriple(String brand, String name, String spec);

    List<PriceTrendPointVo> priceTrend(Long productId);

    List<BestPriceVo> bestPrice(Long productId);
}
