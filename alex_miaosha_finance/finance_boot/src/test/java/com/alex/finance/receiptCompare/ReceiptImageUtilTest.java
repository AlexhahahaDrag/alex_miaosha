package com.alex.finance.receiptCompare;

import com.alex.common.exception.SystemException;
import com.alex.finance.receiptCompare.support.ReceiptConstants;
import com.alex.finance.receiptCompare.support.ReceiptImageUtil;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReceiptImageUtilTest {

    @Test
    void sha256Hex_should_be_stable_64_char_lowercase() {
        String hash1 = ReceiptImageUtil.sha256Hex("same-receipt".getBytes(StandardCharsets.UTF_8));
        String hash2 = ReceiptImageUtil.sha256Hex("same-receipt".getBytes(StandardCharsets.UTF_8));
        assertEquals(hash1, hash2);
        assertEquals(64, hash1.length());
        assertTrue(hash1.matches("[0-9a-f]{64}"));
    }

    @Test
    void compressToBase64_should_shrink_long_edge_and_reject_non_image() throws Exception {
        BufferedImage wide = new BufferedImage(2400, 800, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(wide, "jpg", out);

        String base64 = ReceiptImageUtil.compressToBase64(out.toByteArray());
        BufferedImage decoded = ImageIO.read(new java.io.ByteArrayInputStream(Base64.getDecoder().decode(base64)));
        assertTrue(decoded.getWidth() <= ReceiptConstants.COMPRESS_MAX_EDGE);
        assertTrue(decoded.getHeight() <= ReceiptConstants.COMPRESS_MAX_EDGE);

        assertThrows(SystemException.class,
                () -> ReceiptImageUtil.compressToBase64("not an image".getBytes(StandardCharsets.UTF_8)));
    }
}
