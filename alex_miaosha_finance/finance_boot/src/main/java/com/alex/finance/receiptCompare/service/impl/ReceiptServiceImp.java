package com.alex.finance.receiptCompare.service.impl;

import com.alex.api.finance.receiptCompare.query.ReceiptItemUpdateReq;
import com.alex.api.finance.receiptCompare.query.ReceiptQuery;
import com.alex.api.finance.receiptCompare.query.ReceiptUpdateReq;
import com.alex.api.finance.receiptCompare.vo.MonthlyStatVo;
import com.alex.api.finance.receiptCompare.vo.ReceiptDetailVo;
import com.alex.api.finance.receiptCompare.vo.ReceiptInfoVo;
import com.alex.api.finance.receiptCompare.vo.ReceiptPendingSummaryVo;
import com.alex.api.finance.receiptCompare.vo.ReceiptOcrVo;
import com.alex.api.oss.fileInfo.api.OssApi;
import com.alex.api.oss.fileInfo.vo.FileInfoVo;
import com.alex.api.user.userInfo.vo.TUserVo;
import com.alex.base.common.Result;
import com.alex.base.enums.ResultEnum;
import com.alex.common.exception.SystemException;
import com.alex.common.utils.date.DateUtils;
import com.alex.finance.receiptCompare.ai.ReceiptAiService;
import com.alex.finance.receiptCompare.entity.ReceiptInfo;
import com.alex.finance.receiptCompare.entity.ReceiptItemInfo;
import com.alex.finance.receiptCompare.entity.ReceiptMarketCardInfo;
import com.alex.finance.receiptCompare.entity.ReceiptProductAliasInfo;
import com.alex.finance.receiptCompare.mapper.ReceiptInfoMapper;
import com.alex.finance.receiptCompare.mapper.ReceiptProductAliasInfoMapper;
import com.alex.finance.receiptCompare.mapper.ReceiptItemInfoMapper;
import com.alex.finance.receiptCompare.service.ReceiptMarketCardService;
import com.alex.finance.receiptCompare.service.ReceiptService;
import com.alex.finance.receiptCompare.support.ReceiptAmountSupport;
import com.alex.finance.receiptCompare.support.ReceiptAmountSupport.ComputedItem;
import com.alex.finance.receiptCompare.support.ReceiptConstants;
import com.alex.finance.receiptCompare.support.ReceiptDataScopeSupport;
import com.alex.finance.receiptCompare.support.ReceiptEntitySupport;
import com.alex.finance.receiptCompare.support.ReceiptImageUtil;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReceiptServiceImp implements ReceiptService {

    private final ReceiptInfoMapper receiptMapper;
    private final ReceiptItemInfoMapper itemMapper;
    private final ReceiptProductAliasInfoMapper aliasMapper;
    private final ReceiptMarketCardService cardService;
    private final ReceiptUploadTxService uploadTxService;
    private final ReceiptAiService receiptAiService;
    private final ReceiptDataScopeSupport dataScopeSupport;
    private final OssApi ossApi;
    private final ObjectMapper objectMapper;

    // ── 上传识别：先占坑再 OSS/AI，唯一键兜并发，失败补偿孤立文件 ───────────

    @Override
    public ReceiptDetailVo upload(MultipartFile file, String receiptType, Long marketCardId) {
        String type = ReceiptAmountSupport.normalizeReceiptType(receiptType);
        byte[] bytes = ReceiptImageUtil.readImage(file);
        String imageHash = ReceiptImageUtil.sha256Hex(bytes);
        TUserVo loginUser = dataScopeSupport.requireLoginUser();
        Long userId = loginUser.getId();
        Long orgId = dataScopeSupport.loginOrgId(loginUser);

        // 1. 幂等先查
        ReceiptInfo existing = receiptMapper.findByUserAndImageHash(userId, imageHash);
        if (existing != null) {
            return detail(existing.getId(), true);
        }
        if (marketCardId != null && cardService.getCard(marketCardId) == null) {
            throw SystemException.param("指定超市卡不存在或无权访问");
        }

        // 2. 以 (user_id, image_hash) 插入 PENDING 占坑；并发冲突时直接回查已有小票
        LocalDateTime now = DateUtils.now();
        ReceiptInfo placeholder = new ReceiptInfo();
        placeholder.setOrgId(orgId)
                .setUserId(userId)
                .setMarketCardId(marketCardId)
                .setReceiptType(type)
                .setPurchaseTime(now)
                .setTotalAmount(ReceiptAmountSupport.ZERO)
                .setOrderDiscount(ReceiptAmountSupport.ZERO)
                .setPayAmount(ReceiptAmountSupport.ZERO)
                .setCheckStatus(ReceiptConstants.CHECK_STATUS_PENDING)
                .setImageHash(imageHash);
        ReceiptEntitySupport.init(placeholder, userId, now);
        try {
            receiptMapper.insert(placeholder);
        } catch (DuplicateKeyException e) {
            ReceiptInfo duplicate = receiptMapper.findByUserAndImageHash(userId, imageHash);
            if (duplicate != null) {
                return detail(duplicate.getId(), true);
            }
            throw SystemException.system("小票重复上传，请重试");
        }

        Long fileInfoId = null;
        try {
            // 3. 原图存 OSS，表内仅存 file_info_id
            Result<FileInfoVo> ossResult = ossApi.add("receipt",
                    new ByteArrayMultipartFile(bytes, "receipt.jpg", imageHash + ".jpg"));
            if (ossResult == null || !ResultEnum.SUCCESS.getCode().equals(ossResult.getCode())
                    || ossResult.getData() == null || ossResult.getData().getId() == null) {
                throw SystemException.system("原图上传失败："
                        + (ossResult == null ? "空响应" : ossResult.getMessage()));
            }
            fileInfoId = ossResult.getData().getId();
            receiptMapper.updateFileInfoId(placeholder.getId(), userId, fileInfoId, userId, now);

            // 4. 压缩副本调 AI 视觉识别并校验 JSON 契约
            ReceiptOcrVo ocr = receiptAiService.recognize(bytes, type, userId);
            String ocrRaw;
            try {
                ocrRaw = objectMapper.writeValueAsString(ocr);
            } catch (Exception e) {
                throw SystemException.system("识别结果序列化失败：" + e.getMessage());
            }

            // 5. 独立事务 Bean 内落明细、归一、金额校验与扣卡
            uploadTxService.completeUpload(placeholder.getId(), userId, orgId,
                    type, marketCardId, ocr, ocrRaw);
            return detail(placeholder.getId(), false);
        } catch (Exception e) {
            log.warn("小票识别入库失败，执行补偿：receiptId={}, fileInfoId={}, err={}",
                    placeholder.getId(), fileInfoId, e.getMessage());
            compensateFailedUpload(placeholder.getId(), userId, imageHash, fileInfoId);
            throw e;
        }
    }

    private void compensateFailedUpload(Long receiptId, Long userId, String imageHash, Long fileInfoId) {
        try {
            receiptMapper.logicalDeleteWithHashOffset(receiptId, userId, imageHash, userId, DateUtils.now());
        } catch (Exception ex) {
            log.error("清理占坑小票失败：receiptId={}", receiptId, ex);
        }
        if (fileInfoId != null) {
            try {
                Result<Boolean> res = ossApi.delete(String.valueOf(fileInfoId));
                if (res == null || !ResultEnum.SUCCESS.getCode().equals(res.getCode())) {
                    log.warn("补偿删除孤立 OSS 文件失败：fileInfoId={}", fileInfoId);
                }
            } catch (Exception ex) {
                log.warn("补偿删除孤立 OSS 文件异常：fileInfoId={}, err={}", fileInfoId, ex.getMessage());
            }
        }
    }

    // ── 查询 ──────────────────────────────────────────────────────────────────

    @Override
    public Page<ReceiptInfoVo> getPage(Long pageNum, Long pageSize, ReceiptQuery query) {
        Page<ReceiptInfoVo> page = receiptMapper.getPage(
                new Page<>(pageNum == null ? 1 : pageNum, pageSize == null ? 10 : pageSize), query);
        fillImageUrls(page.getRecords());
        return page;
    }

    @Override
    public ReceiptDetailVo getDetail(Long id) {
        return detail(id, false);
    }

    private ReceiptDetailVo detail(Long id, boolean duplicate) {
        ReceiptInfoVo vo = receiptMapper.getScoped(id);
        if (vo == null) {
            throw SystemException.param("小票不存在或无权访问");
        }
        fillImageUrls(List.of(vo));
        ReceiptDetailVo detail = new ReceiptDetailVo();
        detail.setReceipt(vo);
        detail.setItems(itemMapper.listByReceipt(id));
        detail.setDuplicate(duplicate);
        return detail;
    }

    @Override
    public List<MonthlyStatVo> statsMonthly(LocalDateTime startTime, LocalDateTime endTime) {
        return receiptMapper.statsMonthly(startTime, endTime);
    }

    @Override
    public ReceiptPendingSummaryVo pendingSummary() {
        return receiptMapper.pendingSummary();
    }

    // ── 纠错 / 补扣 / 冲正联动 ────────────────────────────────────────────────

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ReceiptDetailVo update(Long id, ReceiptUpdateReq req) {
        if (req == null) {
            throw SystemException.param("纠错参数不能为空");
        }
        Long userId = dataScopeSupport.loginUserId();
        Long orgId = dataScopeSupport.loginOrgId(dataScopeSupport.requireLoginUser());
        ReceiptInfo receipt = receiptMapper.lockById(id);
        dataScopeSupport.assertAccessible(receipt == null ? null : receipt.getUserId(),
                receipt == null ? null : receipt.getOrgId(), "小票");
        if (receipt == null) {
            throw SystemException.param("小票不存在");
        }

        String oldPayWay = receipt.getPayWay();
        Long oldCardId = receipt.getMarketCardId();
        BigDecimal oldPayAmount = receipt.getPayAmount();
        String oldStatus = receipt.getCheckStatus();
        boolean hadCardDeduction = cardService.hasCardDeduction(id);

        Long newCardId = req.getMarketCardId() != null ? req.getMarketCardId() : oldCardId;
        ReceiptMarketCardInfo card = newCardId == null ? null : requireAccessibleCard(newCardId, userId);
        String newReceiptType = StringUtils.hasText(req.getReceiptType())
                ? ReceiptAmountSupport.normalizeReceiptType(req.getReceiptType()) : receipt.getReceiptType();
        BigDecimal orderDiscount = req.getOrderDiscount() != null
                ? ReceiptAmountSupport.scale2(req.getOrderDiscount())
                : ReceiptAmountSupport.nvl2(receipt.getOrderDiscount());
        String payWay = StringUtils.hasText(req.getPayWay()) ? req.getPayWay() : oldPayWay;
        if (StringUtils.hasText(req.getPayWaySource())) {
            receipt.setPayWaySource(req.getPayWaySource());
        } else if (StringUtils.hasText(req.getPayWay())) {
            receipt.setPayWaySource(ReceiptConstants.PAY_WAY_SOURCE_MANUAL);
        }

        BigDecimal sumActual;
        BigDecimal totalAmount;
        if (req.getItems() != null) {
            List<ComputedItem> computed = new ArrayList<>();
            for (ReceiptItemUpdateReq itemReq : req.getItems()) {
                computed.add(ReceiptAmountSupport.computeItem(
                        itemReq.getRawName(), null, itemReq.getRawName(), null,
                        itemReq.getUnitPrice(), itemReq.getQuantity(), itemReq.getDiscount(),
                        itemReq.getAmount(), itemReq.getIsPurchased() == null ? 1 : itemReq.getIsPurchased()));
            }
            totalAmount = computed.stream().map(ComputedItem::getAmount)
                    .reduce(ReceiptAmountSupport.ZERO, BigDecimal::add);
            sumActual = computed.stream().map(ComputedItem::getActualAmount)
                    .reduce(ReceiptAmountSupport.ZERO, BigDecimal::add);
            replaceItems(receipt, computed, req.getItems(), userId, orgId);
        } else {
            List<ReceiptItemInfo> existingItems = itemMapper.findByReceiptId(id);
            totalAmount = existingItems.stream().map(ReceiptItemInfo::getAmount)
                    .filter(Objects::nonNull).reduce(ReceiptAmountSupport.ZERO, BigDecimal::add);
            sumActual = existingItems.stream().map(ReceiptItemInfo::getActualAmount)
                    .filter(Objects::nonNull).reduce(ReceiptAmountSupport.ZERO, BigDecimal::add);
        }

        BigDecimal payAmount = req.getPayAmount() != null
                ? ReceiptAmountSupport.scale2(req.getPayAmount())
                : ReceiptAmountSupport.nvl2(receipt.getPayAmount());
        boolean priceTag = ReceiptConstants.RECEIPT_TYPE_PRICE_TAG.equals(newReceiptType);
        if (priceTag) {
            payAmount = ReceiptAmountSupport.ZERO;
            payWay = null;
        } else if (payWay == null) {
            payWay = ReceiptAmountSupport.resolvePayWay(null,
                    card != null && card.getHasCard() != null && card.getHasCard() == 1, false);
        }

        String checkStatus = ReceiptAmountSupport.determineCheckStatus(
                priceTag, newCardId, sumActual, orderDiscount, payAmount);
        boolean accountingChanged = !Objects.equals(oldPayAmount, payAmount)
                || !Objects.equals(oldPayWay, payWay)
                || !Objects.equals(oldCardId, newCardId)
                || !Objects.equals(oldStatus, checkStatus);

        // 仅当账务口径变化且此前已扣卡时写 REVERSE 冲正
        if (hadCardDeduction && accountingChanged) {
            cardService.reverseCardTxnsForReceipt(id, userId, "小票纠错冲正");
        }

        LocalDateTime now = DateUtils.now();
        receipt.setMarketCardId(newCardId)
                .setReceiptType(newReceiptType)
                .setPurchaseTime(req.getPurchaseTime() != null ? req.getPurchaseTime() : receipt.getPurchaseTime())
                .setTotalAmount(totalAmount)
                .setOrderDiscount(orderDiscount)
                .setPayAmount(payAmount)
                .setPayWay(payWay)
                .setCheckStatus(checkStatus)
                .setRemark(req.getRemark() != null ? req.getRemark() : receipt.getRemark());
        ReceiptEntitySupport.touch(receipt, userId, now);
        receiptMapper.updateById(receipt);

        // 仅改商品归一不产生多余卡流水
        if (accountingChanged) {
            uploadTxService.deductIfEligible(receipt, card, userId);
        }
        return detail(id, false);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean delete(Long id) {
        Long userId = dataScopeSupport.loginUserId();
        ReceiptInfo receipt = receiptMapper.lockById(id);
        dataScopeSupport.assertAccessible(receipt == null ? null : receipt.getUserId(),
                receipt == null ? null : receipt.getOrgId(), "小票");
        if (receipt == null) {
            return false;
        }
        LocalDateTime now = DateUtils.now();
        // 已扣卡先冲正退回，再逻辑删除并偏移 image_hash 释放同图重传占用
        cardService.reverseCardTxnsForReceipt(id, userId, "小票作废冲正");
        receiptMapper.logicalDeleteWithHashOffset(id, userId, receipt.getImageHash(), userId, now);
        itemMapper.logicalDeleteByReceiptId(id, userId, userId, now);
        if (receipt.getFileInfoId() != null) {
            try {
                ossApi.delete(String.valueOf(receipt.getFileInfoId()));
            } catch (Exception ex) {
                log.warn("作废小票删除原图失败：fileInfoId={}, err={}",
                        receipt.getFileInfoId(), ex.getMessage());
            }
        }
        return true;
    }

    // ── 内部辅助 ──────────────────────────────────────────────────────────────

    private ReceiptMarketCardInfo requireAccessibleCard(Long cardId, Long userId) {
        com.alex.api.finance.receiptCompare.vo.MarketCardVo vo = cardService.getCard(cardId);
        if (vo == null) {
            throw SystemException.param("超市购物卡不存在或无权访问");
        }
        ReceiptMarketCardInfo card = new ReceiptMarketCardInfo();
        BeanUtils.copyProperties(vo, card);
        if (!userId.equals(card.getUserId())) {
            throw com.alex.common.exception.UserException.forbidden("无权使用该超市购物卡");
        }
        return card;
    }

    private void replaceItems(ReceiptInfo receipt, List<ComputedItem> computed,
                              List<ReceiptItemUpdateReq> reqs, Long userId, Long orgId) {
        LocalDateTime now = DateUtils.now();
        itemMapper.logicalDeleteByReceiptId(receipt.getId(), userId, userId, now);
        List<String> rawNames = computed.stream().map(ComputedItem::getRawName).distinct().toList();
        Map<String, Long> aliasMap = new HashMap<>();
        for (ReceiptProductAliasInfo alias : aliasMapper.findByUserAndRawNames(userId, rawNames)) {
            aliasMap.putIfAbsent(alias.getRawName(), alias.getProductId());
        }
        for (int i = 0; i < computed.size(); i++) {
            ReceiptItemUpdateReq req = reqs.get(i);
            ComputedItem item = computed.get(i);
            Long productId = req.getProductId() != null ? req.getProductId() : aliasMap.get(item.getRawName());
            ReceiptItemInfo entity = new ReceiptItemInfo();
            entity.setOrgId(orgId)
                    .setUserId(userId)
                    .setReceiptId(receipt.getId())
                    .setProductId(productId)
                    .setRawName(item.getRawName())
                    .setUnitPrice(item.getUnitPrice())
                    .setQuantity(item.getQuantity())
                    .setDiscount(item.getDiscount())
                    .setAmount(item.getAmount())
                    .setActualAmount(item.getActualAmount())
                    .setIsPurchased(item.getIsPurchased());
            ReceiptEntitySupport.init(entity, userId, now);
            itemMapper.insert(entity);
        }
    }

    private void fillImageUrls(List<ReceiptInfoVo> vos) {
        if (vos == null || vos.isEmpty()) {
            return;
        }
        List<Long> fileIds = vos.stream().map(ReceiptInfoVo::getFileInfoId)
                .filter(Objects::nonNull).distinct().toList();
        if (fileIds.isEmpty()) {
            return;
        }
        try {
            Result<List<FileInfoVo>> res = ossApi.getFileInfo(fileIds, false);
            if (res == null || !ResultEnum.SUCCESS.getCode().equals(res.getCode())
                    || res.getData() == null) {
                return;
            }
            Map<Long, String> urlMap = new HashMap<>();
            for (FileInfoVo file : res.getData()) {
                if (file != null && file.getId() != null) {
                    String url = StringUtils.hasText(file.getPreUrl()) ? file.getPreUrl() : file.getUrl();
                    if (StringUtils.hasText(url)) {
                        urlMap.put(file.getId(), url);
                    }
                }
            }
            for (ReceiptInfoVo vo : vos) {
                if (vo.getFileInfoId() != null) {
                    vo.setImageUrl(urlMap.get(vo.getFileInfoId()));
                }
            }
        } catch (Exception ex) {
            log.warn("获取小票原图签名直链失败：{}", ex.getMessage());
        }
    }

    /** 将字节数组包装为 MultipartFile 供 OSS Feign 复用。 */
    private static class ByteArrayMultipartFile implements MultipartFile {
        private final byte[] bytes;
        private final String name;
        private final String originalFilename;

        ByteArrayMultipartFile(byte[] bytes, String name, String originalFilename) {
            this.bytes = bytes;
            this.name = name;
            this.originalFilename = originalFilename;
        }

        @Override public String getName() { return name; }
        @Override public String getOriginalFilename() { return originalFilename; }
        @Override public String getContentType() { return "image/jpeg"; }
        @Override public boolean isEmpty() { return bytes == null || bytes.length == 0; }
        @Override public long getSize() { return bytes == null ? 0 : bytes.length; }
        @Override public byte[] getBytes() { return bytes; }
        @Override public java.io.InputStream getInputStream() { return new java.io.ByteArrayInputStream(bytes); }
        @Override public void transferTo(java.io.File dest) throws java.io.IOException {
            java.nio.file.Files.write(dest.toPath(), bytes);
        }
    }
}
