package com.alex.finance.gift.analysis.controller;

import com.alex.common.annotations.rate.LimitType;
import com.alex.common.annotations.rate.RateLimiter;
import com.alex.api.finance.gift.record.vo.GiftRecordSummaryVo;
import com.alex.api.finance.gift.summary.vo.GiftAmountTrendVo;
import com.alex.api.finance.gift.summary.vo.GiftPersonBalanceVo;
import com.alex.api.finance.gift.summary.vo.GiftRankingItemVo;
import com.alex.api.finance.gift.summary.vo.GiftRelationDistributionVo;
import com.alex.api.finance.gift.summary.vo.GiftReturnRecommendationReq;
import com.alex.api.finance.gift.summary.vo.GiftReturnRecommendationVo;
import com.alex.base.common.Result;
import com.alex.finance.gift.analysis.service.GiftAnalysisService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
@Tag(name = "gift analysis api")
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/gift-analysis")
public class GiftAnalysisController {

    private final GiftAnalysisService giftAnalysisService;
    @Operation(summary = "gift analysis overview")
    @GetMapping(value = "/overview")
    public Result<GiftRecordSummaryVo> overview(
            @RequestParam(value = "direction", required = false) String direction) {
        return Result.success(giftAnalysisService.overview(direction));
    }
    @Operation(summary = "gift analysis trend")
    @GetMapping(value = "/trend")
    public Result<List<GiftAmountTrendVo>> trend(
            @RequestParam(value = "period", required = false) String period,
            @RequestParam(value = "direction", required = false) String direction) {
        return Result.success(giftAnalysisService.trend(period, direction));
    }
    @Operation(summary = "gift relation distribution")
    @GetMapping(value = "/relation-distribution")
    public Result<List<GiftRelationDistributionVo>> relationDistribution() {
        return Result.success(giftAnalysisService.relationDistribution());
    }
    @Operation(summary = "gift event ranking")
    @GetMapping(value = "/event-ranking")
    public Result<List<GiftRankingItemVo>> eventRanking() {
        return Result.success(giftAnalysisService.eventRanking());
    }
    @Operation(summary = "gift person ranking")
    @GetMapping(value = "/person-ranking")
    public Result<List<GiftRankingItemVo>> personRanking() {
        return Result.success(giftAnalysisService.personRanking());
    }
    @Operation(summary = "亲友互赠收支平衡矩阵")
    @GetMapping(value = "/balance-matrix")
    public Result<List<GiftPersonBalanceVo>> balanceMatrix(
            @RequestParam(value = "relationType", required = false) String relationType,
            @RequestParam(value = "searchKey", required = false) String searchKey) {
        return Result.success(giftAnalysisService.balanceMatrix(relationType, searchKey));
    }
    @Operation(summary = "AI 智能回礼档位测算推荐")
    @PostMapping(value = "/ai/recommend-return-gift")
    public Result<GiftReturnRecommendationVo> recommendReturnGift(
            @RequestBody GiftReturnRecommendationReq req) {
        return Result.success(giftAnalysisService.recommendReturnGift(req));
    }
    @Operation(summary = "导出亲友互赠收支平衡矩阵")
    @RateLimiter(limitType = LimitType.USER, count = 3, time = 60, message = "礼金平衡矩阵导出过于频繁，请稍后再试")
    @PostMapping(value = "/export-matrix")
    public void exportMatrix(
            @RequestParam(value = "relationType", required = false) String relationType,
            @RequestParam(value = "searchKey", required = false) String searchKey,
            jakarta.servlet.http.HttpServletResponse response) {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=gift_balance_matrix.xlsx");
        giftAnalysisService.exportBalanceMatrix(relationType, searchKey, response);
    }
}

