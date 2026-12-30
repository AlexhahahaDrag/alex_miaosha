package com.alex.api.product.vo.pmsShopProduct;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商品/秒杀营销文案与卖点 AI 生成请求
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "ProductAiCopyReq", description = "商品/秒杀营销文案与卖点 AI 生成请求")
public class ProductAiCopyReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "商品名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String productName;

    @Schema(description = "商品品类/分类")
    private String categoryName;

    @Schema(description = "商品原价(元)")
    private BigDecimal originalPrice;

    @Schema(description = "秒杀促销价(元)")
    private BigDecimal seckillPrice;

    @Schema(description = "目标人群/受众")
    private String targetAudience;

    @Schema(description = "原始商品亮点或规格参数说明")
    private String features;
}
