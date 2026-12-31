package com.alex.ai.service;

import com.alex.ai.engine.AiEngineRouter;
import com.alex.ai.service.impl.AiAnalyzeServiceImpl;
import com.alex.api.ai.vo.AiAnalyzeReq;
import com.alex.common.utils.redis.RedisUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class AiAnalyzeVisionCacheFingerprintTest {

    private final AiAnalyzeServiceImpl service = new AiAnalyzeServiceImpl(
            org.mockito.Mockito.mock(AiEngineRouter.class),
            org.mockito.Mockito.mock(RedisUtils.class),
            new ObjectMapper());

    @Test
    void different_images_should_not_share_cache_fingerprint() {
        AiAnalyzeReq a = new AiAnalyzeReq();
        a.setBizType("receipt-ocr");
        a.setContent("识别小票");
        a.setImages(List.of("IMAGE_A"));

        AiAnalyzeReq b = new AiAnalyzeReq();
        b.setBizType("receipt-ocr");
        b.setContent("识别小票");
        b.setImages(List.of("IMAGE_B"));

        assertNotEquals(service.buildCacheFingerprint(a), service.buildCacheFingerprint(b));

        AiAnalyzeReq aCopy = new AiAnalyzeReq();
        aCopy.setBizType("receipt-ocr");
        aCopy.setContent("识别小票");
        aCopy.setImages(List.of("IMAGE_A"));
        assertEquals(service.buildCacheFingerprint(a), service.buildCacheFingerprint(aCopy));
    }
}
