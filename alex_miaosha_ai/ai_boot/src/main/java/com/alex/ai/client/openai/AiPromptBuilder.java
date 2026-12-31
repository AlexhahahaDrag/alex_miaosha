package com.alex.ai.client.openai;

import com.alex.api.ai.vo.AiAnalyzeReq;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * OpenAI 兼容客户端的 prompt 组装（system JSON 约束 + user 业务字段）。
 */
@Slf4j
public final class AiPromptBuilder {

    /** 小票/价签识别业务类型：system 提示约束为小票识别 JSON 契约。 */
    public static final String BIZ_TYPE_RECEIPT_OCR = "receipt-ocr";

    private static final String RECEIPT_OCR_SYSTEM_PROMPT =
            "你是一个超市购物小票与价签识别助手。请严格只输出一个 JSON 对象，不要输出 Markdown，不要输出多余解释。\n"
                    + "输出格式：{\"marketName\":字符串或null,\"purchaseTime\":\"yyyy-MM-dd HH:mm:ss\"或null,"
                    + "\"totalAmount\":数字,\"orderDiscount\":数字,\"payAmount\":数字,"
                    + "\"payWay\":\"CARD|CASH|OTHER\"或null,"
                    + "\"items\":[{\"rawName\":字符串,\"brand\":字符串或null,\"name\":字符串,\"spec\":字符串或null,"
                    + "\"unitPrice\":数字,\"quantity\":数字,\"discount\":数字,\"amount\":数字}]}\n"
                    + "金额一律输出非负数字（不要带货币符号）；无法识别的字段输出 null 或 0；"
                    + "items 中 amount 为折前小计（单价×数量），discount 为逐项折扣金额；"
                    + "整单优惠填 orderDiscount，实付填 payAmount；价签仅输出 items[0] 的现价/促销价与时间，is_purchased 由调用方按业务类型设置。";

    private AiPromptBuilder() {
    }

    /**
     * 系统提示：约束模型严格输出 JSON。
     */
    public static String buildSystemPrompt(AiAnalyzeReq req) {
        if (req != null && BIZ_TYPE_RECEIPT_OCR.equalsIgnoreCase(req.getBizType())) {
            return RECEIPT_OCR_SYSTEM_PROMPT;
        }
        return "你是一个后端 AI 分析服务。请严格只输出 JSON，不要输出 Markdown，不要输出多余解释。\n"
                + "输出格式：{\"summary\":\"...\",\"keyPoints\":[\"...\",\"...\"]}\n"
                + "keyPoints 数量建议 3-8 条，中文输出。";
    }

    /**
     * 用户侧 content：无图片时返回原有纯文本 String（完全向后兼容）；
     * 有图片时返回 OpenAI 多模态 content part 数组（text + image_url）。
     */
    public static Object buildUserContent(AiAnalyzeReq req, ObjectMapper objectMapper) {
        String prompt = buildUserPrompt(req, objectMapper);
        List<String> images = req == null ? null : req.getImages();
        if (images == null || images.isEmpty()) {
            return prompt;
        }
        List<Map<String, Object>> parts = new ArrayList<>();
        Map<String, Object> textPart = new LinkedHashMap<>();
        textPart.put("type", "text");
        textPart.put("text", prompt);
        parts.add(textPart);
        for (String image : images) {
            if (image == null || image.trim().isEmpty()) {
                continue;
            }
            String url = image.startsWith("data:") ? image : "data:image/jpeg;base64," + image.trim();
            Map<String, Object> imageUrl = new LinkedHashMap<>();
            imageUrl.put("url", url);
            Map<String, Object> part = new LinkedHashMap<>();
            part.put("type", "image_url");
            part.put("image_url", imageUrl);
            parts.add(part);
        }
        return parts;
    }

    /**
     * 用户提示：bizType / depth / context / content。
     * context 序列化失败时忽略，不抛异常。
     */
    public static String buildUserPrompt(AiAnalyzeReq req, ObjectMapper objectMapper) {
        String bizType = req == null ? null : req.getBizType();
        Integer depth = req == null ? null : req.getDepth();
        Map<String, Object> context = req == null ? null : req.getContext();
        Map<String, Object> prunedContext = AiContextPruner.pruneContext(context, objectMapper);
        String content = req == null ? null : req.getContent();
        String sanitizedContent = AiPromptSanitizer.sanitizeContent(content);

        StringBuilder sb = new StringBuilder();
        sb.append("bizType=").append(bizType == null ? "default" : bizType).append("\n");
        sb.append("depth=").append(depth == null ? 1 : depth).append("\n");
        if (prunedContext != null && !prunedContext.isEmpty() && objectMapper != null) {
            try {
                String contextJson = objectMapper.writeValueAsString(prunedContext);
                sb.append("context=").append(contextJson).append("\n");
            } catch (Exception e) {
                log.warn("OpenAI context 序列化失败，将忽略 context。");
            }
        }
        sb.append("content=").append(sanitizedContent);
        return sb.toString();
    }
}
