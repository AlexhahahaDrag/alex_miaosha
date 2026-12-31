package com.alex.finance.receiptCompare.service.impl;

import com.alex.api.finance.receiptCompare.query.ProductQuery;
import com.alex.api.finance.receiptCompare.vo.BestPriceVo;
import com.alex.api.finance.receiptCompare.vo.PriceTrendPointVo;
import com.alex.api.finance.receiptCompare.vo.ProductVo;
import com.alex.common.exception.SystemException;
import com.alex.common.utils.date.DateUtils;
import com.alex.finance.receiptCompare.entity.ReceiptProductInfo;
import com.alex.finance.receiptCompare.mapper.ReceiptItemInfoMapper;
import com.alex.finance.receiptCompare.mapper.ReceiptProductInfoMapper;
import com.alex.finance.receiptCompare.service.ReceiptProductService;
import com.alex.finance.receiptCompare.support.ReceiptDataScopeSupport;
import com.alex.finance.receiptCompare.support.ReceiptEntitySupport;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 标准商品为全局共享比价库，不按 user_id 隔离，不挂用户级数据权限。
 * 走势/最低价查询的明细表走挂 @DataPermission 的自定义方法。
 */
@Service
@RequiredArgsConstructor
public class ReceiptProductServiceImp implements ReceiptProductService {

    private final ReceiptProductInfoMapper productMapper;
    private final ReceiptItemInfoMapper itemMapper;
    private final ReceiptDataScopeSupport dataScopeSupport;

    @Override
    public List<ProductVo> search(ProductQuery query) {
        return productMapper.search(query).stream()
                .map(this::toVo)
                .toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductVo createProduct(ProductVo vo) {
        if (vo == null || !StringUtils.hasText(vo.getName())) {
            throw SystemException.param("商品名不能为空");
        }
        String brand = normalize(vo.getBrand());
        String name = vo.getName().trim();
        String spec = normalize(vo.getSpec());
        ReceiptProductInfo exists = productMapper.findByTriple(brand, name, spec);
        if (exists != null) {
            return toVo(exists);
        }
        Long userId = dataScopeSupport.loginUserId();
        LocalDateTime now = DateUtils.now();
        ReceiptProductInfo entity = new ReceiptProductInfo();
        entity.setBrand(brand)
                .setName(name)
                .setSpec(spec)
                .setCategory(vo.getCategory())
                .setUnit(vo.getUnit())
                .setRemark(vo.getRemark());
        ReceiptEntitySupport.init(entity, userId, now);
        productMapper.insert(entity);
        return toVo(entity);
    }

    @Override
    public ReceiptProductInfo findByTriple(String brand, String name, String spec) {
        return productMapper.findByTriple(normalize(brand), normalize(name), normalize(spec));
    }

    @Override
    public List<PriceTrendPointVo> priceTrend(Long productId) {
        if (productId == null || productMapper.selectById(productId) == null) {
            throw SystemException.param("标准商品不存在");
        }
        return itemMapper.priceTrend(productId);
    }

    @Override
    public List<BestPriceVo> bestPrice(Long productId) {
        if (productId == null || productMapper.selectById(productId) == null) {
            throw SystemException.param("标准商品不存在");
        }
        return itemMapper.bestPrice(productId);
    }

    /** 入库前统一 trim 并将 null 转为空串，避免 NULL 联合唯一键不去重。 */
    public static String normalize(String value) {
        return value == null ? "" : value.trim();
    }

    private ProductVo toVo(ReceiptProductInfo entity) {
        ProductVo vo = new ProductVo();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}
