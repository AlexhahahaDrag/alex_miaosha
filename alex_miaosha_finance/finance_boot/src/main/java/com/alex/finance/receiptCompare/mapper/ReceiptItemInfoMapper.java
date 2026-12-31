package com.alex.finance.receiptCompare.mapper;

import com.alex.api.finance.receiptCompare.vo.BestPriceVo;
import com.alex.api.finance.receiptCompare.vo.PendingItemVo;
import com.alex.api.finance.receiptCompare.vo.PriceTrendPointVo;
import com.alex.api.finance.receiptCompare.vo.ReceiptItemVo;
import com.alex.api.user.annotation.DataPermission;
import com.alex.finance.receiptCompare.entity.ReceiptItemInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ReceiptItemInfoMapper extends BaseMapper<ReceiptItemInfo> {

    /** 数据权限：私有明细表列表与统计必须走挂注解的自定义方法。 */
    @DataPermission(table = "receipt_item_info_t", alias = "i", field = "user_id")
    List<ReceiptItemVo> listByReceipt(@Param("receiptId") Long receiptId);

    @DataPermission(table = "receipt_item_info_t", alias = "i", field = "user_id")
    List<PendingItemVo> listPending(@Param("limit") Integer limit);

    @DataPermission(table = "receipt_item_info_t", alias = "i", field = "user_id")
    List<PriceTrendPointVo> priceTrend(@Param("productId") Long productId);

    @DataPermission(table = "receipt_item_info_t", alias = "i", field = "user_id")
    List<BestPriceVo> bestPrice(@Param("productId") Long productId);

    /** 内部查询：调用方已断言小票访问权限。 */
    List<ReceiptItemInfo> findByReceiptId(@Param("receiptId") Long receiptId);

    int logicalDeleteByReceiptId(@Param("receiptId") Long receiptId,
                                 @Param("userId") Long userId,
                                 @Param("operator") Long operator,
                                 @Param("now") java.time.LocalDateTime now);
}
