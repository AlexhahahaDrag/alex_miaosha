package com.alex.api.ai.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.Map;

/**
 * AI Agent：
 * AI 分析请求
 * - 作为跨模块的“契约对象”（Feign/Controller 入参）
 */
@Data
@Schema(name = "AiAnalyzeReq", description = "AI 分析请求")
public class AiAnalyzeReq implements Serializable {

    @Schema(description = "业务类型（可选，如 finance/coupon/order 等）")
    private String bizType;

    @Schema(description = "待分析内容（必填）")
    private String content;

    @Schema(description = "上下文（可选，结构化参数）")
    private Map<String, Object> context;

    @Schema(description = "分析深度（可选：1-3，默认 1）")
    private Integer depth;

    /**
     * AI Agent：
     * 以下字段用于在“调用方”按需覆盖服务端默认配置（向后兼容：不传则走服务端默认）
     */
    @Schema(description = "指定引擎（可选：sensenova / deepseek / rule-based），优先级高于服务端默认配置")
    private String engine;

    @Schema(description = "指定模型（可选，例如：deepseek-chat / deepseek-reasoner）")
    private String model;

    @Schema(description = "温度（可选）")
    private Double temperature;

    @Schema(description = "最大 tokens（可选）")
    private Integer maxTokens;
}


