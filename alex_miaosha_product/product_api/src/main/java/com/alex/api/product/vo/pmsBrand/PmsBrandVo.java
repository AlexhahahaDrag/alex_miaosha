package com.alex.api.product.vo.pmsBrand;

import com.alex.common.config.Long2StringSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * description:  品牌Vo
 * author:       alex
 * createDate:   2023-03-05 21:39:54
 * version:      1.0.0
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "PmsBrandVo", description = "品牌Vo")
public class PmsBrandVo {

    @Schema(description = "品牌id")
    @JsonSerialize(using = Long2StringSerializer.class)
    private Long brandId;

    @Schema(description = "品牌名")
    private String name;

    @Schema(description = "品牌logo地址")
    @JsonSerialize(using = Long2StringSerializer.class)
    private Long logo;

    @Schema(description = "品牌logo地址url")
    private String logoUrl;

    @Schema(description = "介绍")
    private String descript;

    @Schema(description = "显示状态[0-不显示；1-显示]")
    private Integer showStatus;

    @Schema(description = "检索首字母")
    private String firstLetter;

    @Schema(description = "排序")
    private Integer sort;

}
