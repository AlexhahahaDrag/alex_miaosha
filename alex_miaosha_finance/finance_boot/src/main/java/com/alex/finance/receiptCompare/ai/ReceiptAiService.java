package com.alex.finance.receiptCompare.ai;

import com.alex.api.ai.api.AiAnalyzeApi;
import com.alex.api.ai.vo.AiAnalyzeReq;
import com.alex.api.ai.vo.AiAnalyzeResp;
import com.alex.api.finance.receiptCompare.vo.ReceiptOcrItemVo;
import com.alex.api.finance.receiptCompare.vo.ReceiptOcrVo;
import com.alex.base.common.Result;
import com.alex.base.enums.ResultEnum;
import com.alex.common.exception.SystemException;
import com.alex.finance.receiptCompare.support.ReceiptConstants;
import com.alex.finance.receiptCompare.support.ReceiptImageUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 小票/价签视觉识别：复用 ai 模块多模态能力，并严格校验第 6 节 OCR JSON 契约。
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ReceiptAiService {

    private final AiAnalyzeApi aiAnalyzeApi;
    private final ObjectMapper objectMapper;

    public ReceiptOcrVo recognize(byte[] imageBytes, String receiptType, Long loginUserId) {
        String base64 = ReceiptImageUtil.compressToBase64(imageBytes);
        boolean priceTag = ReceiptConstants.RECEIPT_TYPE_PRICE_TAG.equals(receiptType);

        AiAnalyzeReq req = new AiAnalyzeReq();
        req.setBizType(ReceiptConstants.AI_BIZ_TYPE_RECEIPT_OCR);
        req.setEngine(ReceiptConstants.AI_ENGINE_VISION);
        req.setContent(priceTag
                ? "识别图中的商品价签，只输出 items[0] 的原文名、品牌、商品名、规格、现价/促销价（unitPrice 与 amount）、purchaseTime（如有），其他字段输出 null 或 0。"
                : "识别图中的超市购物小票/电子订单截图，逐项输出商品明细、折前小计、逐项折扣、整单优惠与实付金额。");
        req.setImages(List.of(base64));
        req.setTemperature(0.1);
        req.setMaxTokens(4096);
        req.setContext(Map.of("userId", String.valueOf(loginUserId), "receiptType", receiptType));

        Result<AiAnalyzeResp> result;
        try {
            result = aiAnalyzeApi.chat(req);
        } catch (Exception e) {
            log.error("调用 AI 视觉识别失败: {}", e.getMessage(), e);
            throw SystemException.system("小票识别服务暂不可用，请稍后重试");
        }
        if (result == null || !ResultEnum.SUCCESS.getCode().equals(result.getCode())
                || result.getData() == null) {
            throw SystemException.system("小票识别失败：" + (result == null ? "空响应" : result.getMessage()));
        }

        String raw = result.getData().getRawContent();
        return parseContract(raw);
    }

    /** 解析并校验识别 JSON 契约；校验失败明确报错，不落脏数据。 */
    public ReceiptOcrVo parseContract(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw SystemException.system("小票识别结果为空，请重试或换一张更清晰的图片");
        }
        String cleaned = raw.trim();
        if (cleaned.startsWith("```")) {
            int firstNewline = cleaned.indexOf('\n');
            if (firstNewline > 0) {
                cleaned = cleaned.substring(firstNewline + 1);
            }
            int lastFence = cleaned.lastIndexOf("```");
            if (lastFence > 0) {
                cleaned = cleaned.substring(0, lastFence);
            }
            cleaned = cleaned.trim();
        }
        ReceiptOcrVo ocr;
        try {
            ocr = objectMapper.readValue(cleaned, ReceiptOcrVo.class);
        } catch (Exception e) {
            log.warn("小票识别 JSON 契约校验失败: {}", e.getMessage());
            throw SystemException.system("小票识别结果格式异常，请重试");
        }
        if (ocr == null || ocr.getItems() == null || ocr.getItems().isEmpty()) {
            throw SystemException.system("未识别到商品明细，请上传更清晰的小票照片");
        }
        for (ReceiptOcrItemVo item : ocr.getItems()) {
            if (item == null || (item.getRawName() == null || item.getRawName().trim().isEmpty())
                    && (item.getName() == null || item.getName().trim().isEmpty())) {
                throw SystemException.system("识别结果存在空商品名，请重试");
            }
            rejectNegative(item.getUnitPrice(), "单价");
            rejectNegative(item.getQuantity(), "数量");
            rejectNegative(item.getDiscount(), "逐项折扣");
            rejectNegative(item.getAmount(), "折前小计");
        }
        rejectNegative(ocr.getTotalAmount(), "折前总额");
        rejectNegative(ocr.getOrderDiscount(), "整单优惠");
        rejectNegative(ocr.getPayAmount(), "实付金额");
        return ocr;
    }

    private void rejectNegative(BigDecimal value, String label) {
        if (value != null && value.signum() < 0) {
            throw SystemException.system("识别结果" + label + "为负数，请重试");
        }
    }
}
