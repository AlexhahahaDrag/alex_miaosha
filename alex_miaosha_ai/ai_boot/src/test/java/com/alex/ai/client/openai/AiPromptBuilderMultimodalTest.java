package com.alex.ai.client.openai;

import com.alex.api.ai.vo.AiAnalyzeReq;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AiPromptBuilderMultimodalTest {

    @Test
    void buildUserContent_without_images_should_keep_plain_string() {
        AiAnalyzeReq req = new AiAnalyzeReq();
        req.setBizType("finance");
        req.setContent("分析本月支出");
        Object content = AiPromptBuilder.buildUserContent(req, new ObjectMapper());
        assertInstanceOf(String.class, content);
        assertTrue(((String) content).contains("content=分析本月支出"));
    }

    @Test
    void buildUserContent_with_images_should_build_multimodal_parts() {
        AiAnalyzeReq req = new AiAnalyzeReq();
        req.setBizType(AiPromptBuilder.BIZ_TYPE_RECEIPT_OCR);
        req.setContent("识别小票");
        req.setImages(List.of("AAAA", "data:image/png;base64,BBBB"));

        Object content = AiPromptBuilder.buildUserContent(req, new ObjectMapper());
        assertInstanceOf(List.class, content);
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> parts = (List<Map<String, Object>>) content;
        assertEquals(3, parts.size());
        assertEquals("text", parts.get(0).get("type"));
        assertEquals("image_url", parts.get(1).get("type"));
        assertEquals("data:image/jpeg;base64,AAAA",
                ((Map<?, ?>) parts.get(1).get("image_url")).get("url"));
        assertEquals("data:image/png;base64,BBBB",
                ((Map<?, ?>) parts.get(2).get("image_url")).get("url"));
        assertTrue(AiPromptBuilder.buildSystemPrompt(req).contains("marketName"));
    }
}
