package com.alex.finance.receiptCompare.service.impl;

import com.alex.api.finance.receiptCompare.query.PendingConfirmReq;
import com.alex.api.finance.receiptCompare.vo.PendingItemVo;
import com.alex.api.finance.receiptCompare.vo.ProductVo;
import com.alex.common.exception.SystemException;
import com.alex.common.utils.date.DateUtils;
import com.alex.finance.receiptCompare.entity.ReceiptItemInfo;
import com.alex.finance.receiptCompare.entity.ReceiptProductAliasInfo;
import com.alex.finance.receiptCompare.mapper.ReceiptItemInfoMapper;
import com.alex.finance.receiptCompare.mapper.ReceiptProductAliasInfoMapper;
import com.alex.finance.receiptCompare.service.ReceiptItemService;
import com.alex.finance.receiptCompare.service.ReceiptProductService;
import com.alex.finance.receiptCompare.support.ReceiptDataScopeSupport;
import com.alex.finance.receiptCompare.support.ReceiptEntitySupport;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReceiptItemServiceImp implements ReceiptItemService {

    private final ReceiptItemInfoMapper itemMapper;
    private final ReceiptProductAliasInfoMapper aliasMapper;
    private final ReceiptProductService productService;
    private final ReceiptDataScopeSupport dataScopeSupport;

    @Override
    public List<PendingItemVo> listPending(Integer limit) {
        return itemMapper.listPending(limit == null || limit <= 0 ? 200 : Math.min(limit, 1000));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int confirm(PendingConfirmReq req) {
        if (req == null || req.getItemIds() == null || req.getItemIds().isEmpty()) {
            throw SystemException.param("请选择待确认的明细");
        }
        if ((req.getProductId() == null) == (req.getNewProduct() == null)) {
            throw SystemException.param("productId 与 newProduct 必须二选一");
        }
        Long productId = req.getProductId();
        if (req.getNewProduct() != null) {
            ProductVo created = productService.createProduct(req.getNewProduct());
            productId = created.getId();
        }
        Long userId = dataScopeSupport.loginUserId();
        LocalDateTime now = DateUtils.now();
        int count = 0;
        for (Long itemId : req.getItemIds().stream().distinct().toList()) {
            ReceiptItemInfo item = itemMapper.selectById(itemId);
            dataScopeSupport.assertAccessible(item == null ? null : item.getUserId(),
                    item == null ? null : item.getOrgId(), "小票明细");
            if (item == null) {
                continue;
            }
            if (!StringUtils.hasText(item.getRawName())) {
                throw SystemException.param("明细原文名为空，无法沉淀别名");
            }
            List<ReceiptProductAliasInfo> existing = aliasMapper.findByUserAndRawNames(userId,
                    List.of(item.getRawName()));
            for (ReceiptProductAliasInfo alias : existing) {
                if (!productId.equals(alias.getProductId())) {
                    throw SystemException.param("原文名「" + item.getRawName() + "」已映射到其他标准商品");
                }
            }
            item.setProductId(productId);
            ReceiptEntitySupport.touch(item, userId, now);
            itemMapper.updateById(item);
            if (existing.isEmpty()) {
                ReceiptProductAliasInfo alias = new ReceiptProductAliasInfo();
                alias.setOrgId(item.getOrgId())
                        .setUserId(userId)
                        .setRawName(item.getRawName())
                        .setProductId(productId);
                ReceiptEntitySupport.init(alias, userId, now);
                aliasMapper.insertIgnore(alias);
            }
            count++;
        }
        return count;
    }
}
