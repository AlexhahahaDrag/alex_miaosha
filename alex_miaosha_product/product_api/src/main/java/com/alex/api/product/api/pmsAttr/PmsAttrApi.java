package com.alex.api.product.api.pmsAttr;

import com.alex.api.product.vo.pmsAttr.PmsAttrVo;
import com.alex.base.common.Result;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

/**
 * description:  商品属性controller
 * author:       alex
 * createDate:   2023-12-28 19:50:53
 * version:      1.0.0
 */
@Component
// @FeignClient(name = "alex-oss-${spring.profiles.active:dev}", configuration = FeignConfig.class)
@RequestMapping(value = "${api.version:/api/v1}/pms-attr")
public interface PmsAttrApi {
    @Operation(summary = "获取商品属性分页", description = "获取商品属性分页")
    @PostMapping(value = "page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "pmsAttrVo")}
    )
    Result<Page<PmsAttrVo>> getPmsAttrPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                            @RequestParam(value = "pageSize", required = false) Long pageSize,
                                            @RequestBody(required = false) PmsAttrVo pmsAttrVo);
    @Operation(summary = "获取商品属性详情", description = "获取商品属性详情")
    @GetMapping
    Result<PmsAttrVo> queryPmsAttr(@RequestParam(value = "id") String id);
    @Operation(summary = "新增商品属性", description = "新增商品属性")
    @PostMapping
    Result<Boolean> addPmsAttr(@RequestBody PmsAttrVo pmsAttrVo);
    @Operation(summary = "修改商品属性", description = "修改商品属性")
    @PutMapping
    Result<Boolean> updatePmsAttr(@RequestBody PmsAttrVo pmsAttrVo);
    @Operation(summary = "刪除商品属性", description = "刪除商品属性")
    @DeleteMapping
    Result<Boolean> deletePmsAttr(@RequestParam("ids") String ids);
}