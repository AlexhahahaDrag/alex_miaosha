package com.alex.finance.receiptCompare.service;

import com.alex.api.finance.receiptCompare.query.MarketCardReq;
import com.alex.api.finance.receiptCompare.vo.MarketCardTxnVo;
import com.alex.api.finance.receiptCompare.vo.MarketCardVo;
import com.alex.finance.receiptCompare.entity.ReceiptMarketCardInfo;

import java.math.BigDecimal;
import java.util.List;

public interface ReceiptMarketCardService {

    List<MarketCardVo> listCards(String keyword);

    MarketCardVo createCard(MarketCardReq req);

    MarketCardVo recharge(Long cardId, MarketCardReq req);

    MarketCardVo adjust(Long cardId, MarketCardReq req);

    List<MarketCardTxnVo> listTxns(Long cardId);

    MarketCardVo getCard(Long cardId);

    /** 按 OCR 识别的超市名（含别名）归一；命中多张或零张返回 null，交由页面人工绑定。 */
    ReceiptMarketCardInfo resolveMarketCard(String marketName, Long userId);

    /** 仅查询该小票是否已发生净扣卡，不做任何冲正。 */
    boolean hasCardDeduction(Long receiptId);

    /** 事务内行锁扣卡/冲正；余额不足返回 false 且不写流水。需由调用方事务包裹。 */
    boolean applyCardTxn(Long cardId,
                         Long userId,
                         String txnType,
                         BigDecimal delta,
                         Long receiptId,
                         String remark);

    /**
     * 冲正某小票已产生的全部净扣卡金额（幂等：冲正后净额归零，重复调用返回 0）。
     * 返回退回金额（正数），未扣卡返回 0。
     */
    BigDecimal reverseCardTxnsForReceipt(Long receiptId, Long userId, String remark);
}
