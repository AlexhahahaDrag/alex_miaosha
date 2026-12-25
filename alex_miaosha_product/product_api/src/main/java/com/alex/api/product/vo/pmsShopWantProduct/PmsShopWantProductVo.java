package com.alex.api.product.vo.pmsShopWantProduct;

import com.alex.common.common.BaseVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.Accessors;

/**
 * description:  商品想买网上商品信息Vo
 * author:       alex
 * createDate:   2023-05-25 16:18:10
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "PmsShopWantProductVo", description = "商品想买网上商品信息Vo")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PmsShopWantProductVo extends BaseVo<PmsShopWantProductVo>{

    @Schema(description = "商品名称")
    private String name;

    @Schema(description = "商铺")
    private String shop;

    @Schema(description = "标签")
    private String icons;

    @Schema(description = "来源")
    private String source;

    @Schema(description = "状态")
    private Integer status;
}
