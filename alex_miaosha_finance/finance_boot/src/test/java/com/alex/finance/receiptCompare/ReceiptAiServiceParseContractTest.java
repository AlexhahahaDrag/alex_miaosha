package com.alex.finance.receiptCompare;

import com.alex.api.ai.api.AiAnalyzeApi;
import com.alex.api.ai.vo.AiAnalyzeReq;
import com.alex.api.ai.vo.AiAnalyzeResp;
import com.alex.api.finance.receiptCompare.vo.ReceiptOcrVo;
import com.alex.base.common.Result;
import com.alex.common.exception.SystemException;
import com.alex.finance.receiptCompare.ai.ReceiptAiService;
import com.alex.finance.receiptCompare.support.ReceiptConstants;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReceiptAiServiceParseContractTest {

    private static final String VALID_OCR = """
            {"marketName":"永辉超市","purchaseTime":"2026-12-31 09:30:00",
             "totalAmount":10.00,"orderDiscount":2.00,"payAmount":8.00,"payWay":"CARD",
             "items":[{"rawName":"伊利纯牛奶","brand":"伊利","name":"纯牛奶","spec":"250ml",
                       "unitPrice":5.00,"quantity":2.0,"discount":0.00,"amount":10.00}]}
            """;

    @Mock
    private AiAnalyzeApi aiAnalyzeApi;

    @Test
    void parseContract_should_accept_markdown_fenced_json() {
        ReceiptAiService service = new ReceiptAiService(aiAnalyzeApi, new ObjectMapper());
        ReceiptOcrVo ocr = service.parseContract("```json\n" + VALID_OCR + "\n```");
        assertEquals("永辉超市", ocr.getMarketName());
        assertEquals(1, ocr.getItems().size());
        assertEquals("伊利纯牛奶", ocr.getItems().get(0).getRawName());
    }

    @Test
    void parseContract_should_reject_negative_amount_or_empty_items() {
        ReceiptAiService service = new ReceiptAiService(aiAnalyzeApi, new ObjectMapper());
        assertThrows(SystemException.class, () -> service.parseContract(""));
        assertThrows(SystemException.class, () -> service.parseContract("not json"));
        assertThrows(SystemException.class, () -> service.parseContract("{\"items\":[]}"));
        assertThrows(SystemException.class,
                () -> service.parseContract(VALID_OCR.replace("\"unitPrice\":5.00", "\"unitPrice\":-5.00")));
    }

    @Test
    void recognize_should_send_vision_request_and_extract_raw_content() throws Exception {
        AiAnalyzeResp resp = new AiAnalyzeResp();
        resp.setRawContent(VALID_OCR);
        when(aiAnalyzeApi.chat(any(AiAnalyzeReq.class))).thenReturn(Result.success(resp));

        BufferedImage image = new BufferedImage(32, 32, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(image, "jpg", out);

        ReceiptAiService service = new ReceiptAiService(aiAnalyzeApi, new ObjectMapper());
        ReceiptOcrVo ocr = service.recognize(out.toByteArray(),
                ReceiptConstants.RECEIPT_TYPE_PAPER, 10001L);

        ArgumentCaptor<AiAnalyzeReq> captor = ArgumentCaptor.forClass(AiAnalyzeReq.class);
        verify(aiAnalyzeApi).chat(captor.capture());
        AiAnalyzeReq sent = captor.getValue();
        assertEquals(ReceiptConstants.AI_BIZ_TYPE_RECEIPT_OCR, sent.getBizType());
        assertEquals(ReceiptConstants.AI_ENGINE_VISION, sent.getEngine());
        assertEquals(1, sent.getImages().size());
        assertEquals("永辉超市", ocr.getMarketName());
        assertNotNull(sent.getContext().get("userId"));
    }
}
