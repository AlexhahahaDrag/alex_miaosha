package com.alex.product.controller.shopProduct;


import com.alex.api.product.vo.product.jd.Content;
import com.alex.base.common.Result;
import com.alex.common.annotations.LogRestRequest;
import com.alex.product.service.shopProduct.ShopProductService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
@Tag(name = "网上商品相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/shopProduct")
public class ShopProductController {

    private final ShopProductService shopProductService;

    @LogRestRequest(apiName = "获取商城商品")
    @Operation(summary = "获取商城商品", description = "获取商城商品")
    @GetMapping("/shopProduct")
    public Result<List<Content>> getShopProduct() {
        return Result.success(shopProductService.getShopProduct());
    }
}
