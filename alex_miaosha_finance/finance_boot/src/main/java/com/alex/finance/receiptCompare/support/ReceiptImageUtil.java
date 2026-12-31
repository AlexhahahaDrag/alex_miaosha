package com.alex.finance.receiptCompare.support;

import com.alex.common.exception.SystemException;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

/** 小票图片 SHA-256 幂等键与视觉模型压缩副本工具。 */
public final class ReceiptImageUtil {

    private static final int MAX_PIXEL_EDGE = 12000;

    private ReceiptImageUtil() {
    }

    public static String sha256Hex(byte[] bytes) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(bytes);
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw SystemException.system("SHA-256 不可用");
        }
    }

    /** 校验并读取上传图片字节。 */
    public static byte[] readImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw SystemException.param("请上传小票或价签图片");
        }
        if (file.getSize() > ReceiptConstants.MAX_IMAGE_BYTES) {
            throw SystemException.param("图片不能超过 10MB");
        }
        try {
            return file.getBytes();
        } catch (IOException e) {
            throw SystemException.param("读取图片失败：" + e.getMessage());
        }
    }

    /**
     * 生成视觉模型用压缩副本 Base64（长边不超过 1600px，JPEG 质量 0.82）。
     * 压缩仅用于 AI 识图，原图仍完整保存至 OSS。
     */
    public static String compressToBase64(byte[] original) {
        try {
            BufferedImage src = ImageIO.read(new ByteArrayInputStream(original));
            if (src == null) {
                throw SystemException.param("仅支持 JPG/PNG/WEBP 等图片格式");
            }
            int width = src.getWidth();
            int height = src.getHeight();
            if (width <= 0 || height <= 0 || width > MAX_PIXEL_EDGE || height > MAX_PIXEL_EDGE) {
                throw SystemException.param("图片尺寸超出允许范围");
            }
            BufferedImage image = src;
            int maxEdge = ReceiptConstants.COMPRESS_MAX_EDGE;
            if (Math.max(width, height) > maxEdge) {
                double scale = (double) maxEdge / Math.max(width, height);
                int targetW = Math.max(1, (int) Math.round(width * scale));
                int targetH = Math.max(1, (int) Math.round(height * scale));
                image = new BufferedImage(targetW, targetH, BufferedImage.TYPE_INT_RGB);
                Graphics2D g = image.createGraphics();
                try {
                    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                    g.drawImage(src, 0, 0, targetW, targetH, null);
                } finally {
                    g.dispose();
                }
            } else if (image.getType() != BufferedImage.TYPE_INT_RGB) {
                BufferedImage rgb = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
                Graphics2D g = rgb.createGraphics();
                try {
                    g.drawImage(src, 0, 0, null);
                } finally {
                    g.dispose();
                }
                image = rgb;
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            if (!ImageIO.write(image, "jpg", out)) {
                throw SystemException.system("图片压缩失败：无 JPG 编码器");
            }
            return Base64.getEncoder().encodeToString(out.toByteArray());
        } catch (SystemException e) {
            throw e;
        } catch (IOException e) {
            throw SystemException.system("图片压缩失败：" + e.getMessage());
        }
    }
}
