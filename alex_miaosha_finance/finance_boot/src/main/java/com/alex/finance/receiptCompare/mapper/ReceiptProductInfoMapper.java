package com.alex.finance.receiptCompare.mapper;

import com.alex.api.finance.receiptCompare.query.ProductQuery;
import com.alex.finance.receiptCompare.entity.ReceiptProductInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 标准商品全局共享比价库，不按 user_id 隔离，不挂用户级数据权限。
 */
@Mapper
public interface ReceiptProductInfoMapper extends BaseMapper<ReceiptProductInfo> {

    List<ReceiptProductInfo> search(@Param("query") ProductQuery query);

    ReceiptProductInfo findByTriple(@Param("brand") String brand,
                                    @Param("name") String name,
                                    @Param("spec") String spec);
}
