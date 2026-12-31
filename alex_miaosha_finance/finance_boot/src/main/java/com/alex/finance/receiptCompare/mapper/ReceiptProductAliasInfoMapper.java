package com.alex.finance.receiptCompare.mapper;

import com.alex.api.user.annotation.DataPermission;
import com.alex.finance.receiptCompare.entity.ReceiptProductAliasInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ReceiptProductAliasInfoMapper extends BaseMapper<ReceiptProductAliasInfo> {

    @DataPermission(table = "receipt_product_alias_info_t", alias = "a", field = "user_id")
    List<ReceiptProductAliasInfo> listScoped();

    /** 内部查询：按当前登录 userId 与原文名批量匹配别名。 */
    List<ReceiptProductAliasInfo> findByUserAndRawNames(@Param("userId") Long userId,
                                                        @Param("rawNames") List<String> rawNames);

    int insertIgnore(@Param("alias") ReceiptProductAliasInfo alias);
}
