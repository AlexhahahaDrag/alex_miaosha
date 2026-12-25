package com.alex.product.controller.pmsShopProduct;

import com.alex.api.product.vo.pmsShopProduct.PmsShopProductVo;
import com.alex.base.common.Result;
import com.alex.common.annotations.AvoidRepeatableCommit;
import com.alex.common.annotations.LogRestRequest;
import com.alex.common.validator.group.Insert;
import com.alex.common.validator.group.Update;
import com.alex.product.service.pmsShopProduct.PmsShopProductService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * description: 商品网上商品信息restApi
 * author: alex
 * createDate: 2023-05-15 14:11:10
 * version: 1.0.0
 */
@Tag(name = "商品网上商品信息相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/pms-shop-product")
public class PmsShopProductController {

    private final PmsShopProductService pmsShopProductService;

    private final com.alex.product.service.ProductAiService productAiService;

    @LogRestRequest(apiName = "获取商品网上商品信息分页")
    @Operation(summary = "获取商品网上商品信息分页", description = "获取商品网上商品信息分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "pmsShopProductVo")}
    )
    public Result<Page<PmsShopProductVo>> getPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                                  @RequestParam(value = "pageSize", required = false) Long pageSize,
                                                  @RequestBody(required = false) PmsShopProductVo pmsShopProductVo) {
        return Result.success(pmsShopProductService.getPage(pageNum, pageSize, pmsShopProductVo));
    }

    @LogRestRequest(apiName = "获取商品网上商品信息详情")
    @Operation(summary = "获取商品网上商品信息详情", description = "获取商品网上商品信息详情")
    @GetMapping
    public Result<PmsShopProductVo> query(@RequestParam(value = "id") String id) {
        return Result.success(pmsShopProductService.queryPmsShopProduct(id));
    }

    @LogRestRequest(apiName = "新增商品网上商品信息")
    @AvoidRepeatableCommit
    @Operation(summary = "新增商品网上商品信息", description = "新增商品网上商品信息")
    @PostMapping
    public Result<Boolean> add(@Validated({Insert.class}) @RequestBody PmsShopProductVo pmsShopProductVo) {
        return Result.success(pmsShopProductService.addPmsShopProduct(pmsShopProductVo));
    }

    @LogRestRequest(apiName = "修改商品网上商品信息")
    @Operation(summary = "修改商品网上商品信息", description = "修改商品网上商品信息")
    @PutMapping
    public Result<Boolean> update(@Validated({Update.class}) @RequestBody PmsShopProductVo pmsShopProductVo) {
        return Result.success(pmsShopProductService.updatePmsShopProduct(pmsShopProductVo));
    }

    @LogRestRequest(apiName = "刪除商品网上商品信息")
    @Operation(summary = "刪除商品网上商品信息", description = "刪除商品网上商品信息")
    @DeleteMapping
    public Result<Boolean> delete(@RequestParam("ids") String ids) {
        return Result.success(pmsShopProductService.deletePmsShopProduct(ids));
    }

    @LogRestRequest(apiName = "获取商品网上最新商品信息分页")
    @Operation(summary = "获取商品网上最新商品信息分页", description = "获取商品网上最新商品信息分页")
    @PostMapping(value = "/newestPage")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "pmsShopProductVo")}
    )
    public Result<Page<PmsShopProductVo>> getNewestProductPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                                               @RequestParam(value = "pageSize", required = false) Long pageSize,
                                                               @RequestBody(required = false) PmsShopProductVo pmsShopProductVo) {
        return Result.success(pmsShopProductService.getNewestProductPage(pageNum, pageSize, pmsShopProductVo));
    }

    @LogRestRequest(apiName = "获取商品网上历史数据")
    @Operation(summary = "获取商品网上历史数据", description = "获取商品网上历史数据")
    @GetMapping(value = "/hisInfo")
    @Parameters({@Parameter(description = "商品id", name = "skuId", required = true),
            @Parameter(description = "开始时间", name = "startTime")})
    public Result<List<PmsShopProductVo>> getProductHisInfo(@RequestParam(value = "skuId") String skuId,
                                                            @RequestParam(value = "startTime", required = false) String startTime) {
        return Result.success(pmsShopProductService.getProductHisInfo(skuId, startTime));
    }

    @LogRestRequest(apiName = "获取商品对比数据")
    @Operation(summary = "获取商品对比数据", description = "获取商品对比数据")
    @GetMapping(value = "/compareInfo")
    @Parameters({@Parameter(description = "商品id", name = "skuId", required = true),
            @Parameter(description = "时间", name = "searchTime")})
    public Result<List<PmsShopProductVo>> getCompareInfo(@RequestParam(value = "skuId") String skuId,
                                                         @RequestParam(value = "searchTime") String searchTime) {
        return Result.success(pmsShopProductService.getCompareInfo(skuId, searchTime));
    }

    @LogRestRequest(apiName = "修改需要对比的商品版本")
    @Operation(summary = "修改需要对比的商品版本", description = "修改需要对比的商品版本")
    @GetMapping(value = "/updateCompareInfo")
    @Parameters({@Parameter(description = "商品id", name = "skuId", required = true),
            @Parameter(description = "选中的记录id", name = "chooseId")})
    public Result<Boolean> updateCompareInfo(@RequestParam(value = "skuId") String skuId,
                                             @RequestParam(value = "chooseId") Long chooseId) {
        return Result.success(pmsShopProductService.updateCompareInfo(skuId, chooseId));
    }

    /**
     * 商品秒杀营销文案与核心卖点 AI 生成
     */
    @LogRestRequest(apiName = "商品秒杀营销文案AI生成")
    @Operation(summary = "商品秒杀营销文案AI生成", description = "根据商品与促销参数智能生成高转化营销文案与核心卖点")
    @PostMapping(value = "/ai-copy")
    public Result<com.alex.api.product.vo.pmsShopProduct.ProductAiCopyVo> aiCopy(@RequestBody com.alex.api.product.vo.pmsShopProduct.ProductAiCopyReq req) {
        return Result.success(productAiService.generateMarketingCopy(req));
    }
}
