package com.alex.finance.receiptCompare.mapper;

import com.alex.api.finance.receiptCompare.vo.MarketCardTxnVo;
import com.alex.api.user.annotation.DataPermission;
import com.alex.finance.receiptCompare.entity.ReceiptMarketCardTxnInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ReceiptMarketCardTxnInfoMapper extends BaseMapper<ReceiptMarketCardTxnInfo> {

    @DataPermission(table = "receipt_market_card_txn_info_t", alias = "t", field = "user_id")
    List<MarketCardTxnVo> listByCard(@Param("cardId") Long cardId);

    /** 内部查询：用于判断小票是否已扣卡，调用方须已通过小票数据权限断言。 */
    List<ReceiptMarketCardTxnInfo> findByReceiptId(@Param("receiptId") Long receiptId);
}
