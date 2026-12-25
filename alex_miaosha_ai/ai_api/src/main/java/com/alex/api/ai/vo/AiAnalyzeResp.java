package com.alex.api.ai.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * AI Agent：
 * AI 分析响应
 * - 作为跨模块的“契约对象”（Feign/Controller 出参）
 */
@Data
@Schema(name = "AiAnalyzeResp", description = "AI 分析响应")
public class AiAnalyzeResp implements Serializable {

    @Schema(description = "请求ID（便于链路追踪）")
    private String requestId;

    @Schema(description = "摘要")
    private String summary;

    @Schema(description = "关键要点")
    private List<String> keyPoints;

    @Schema(description = "使用的模型/策略标识（例如 rule-based / llm-openai / llm-local）")
    private String engine;

    @Schema(description = "耗时（毫秒）")
    private Long costMs;
}


