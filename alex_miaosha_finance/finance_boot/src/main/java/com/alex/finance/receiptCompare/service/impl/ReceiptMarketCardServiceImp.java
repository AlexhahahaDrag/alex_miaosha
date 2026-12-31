package com.alex.finance.receiptCompare.service.impl;

import com.alex.api.finance.receiptCompare.query.MarketCardReq;
import com.alex.api.finance.receiptCompare.vo.MarketCardTxnVo;
import com.alex.api.finance.receiptCompare.vo.MarketCardVo;
import com.alex.common.exception.SystemException;
import com.alex.common.utils.date.DateUtils;
import com.alex.finance.receiptCompare.entity.ReceiptMarketCardInfo;
import com.alex.finance.receiptCompare.entity.ReceiptMarketCardTxnInfo;
import com.alex.finance.receiptCompare.mapper.ReceiptMarketCardInfoMapper;
import com.alex.finance.receiptCompare.mapper.ReceiptMarketCardTxnInfoMapper;
import com.alex.finance.receiptCompare.service.ReceiptMarketCardService;
import com.alex.finance.receiptCompare.support.ReceiptConstants;
import com.alex.finance.receiptCompare.support.ReceiptDataScopeSupport;
import com.alex.finance.receiptCompare.support.ReceiptEntitySupport;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReceiptMarketCardServiceImp implements ReceiptMarketCardService {

    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    private final ReceiptMarketCardInfoMapper cardMapper;
    private final ReceiptMarketCardTxnInfoMapper txnMapper;
    private final ReceiptDataScopeSupport dataScopeSupport;

    @Override
    public List<MarketCardVo> listCards(String keyword) {
        return cardMapper.listScoped(keyword).stream()
                .map(this::toVo)
                .toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MarketCardVo createCard(MarketCardReq req) {
        if (req == null || !StringUtils.hasText(req.getMarketName())) {
            throw SystemException.param("超市名不能为空");
        }
        String marketName = req.getMarketName().trim();
        Integer hasCard = req.getHasCard() == null ? 1 : req.getHasCard();
        if (hasCard != 0 && hasCard != 1) {
            throw SystemException.param("hasCard 只能为 0 或 1");
        }
        List<String> candidateNames = normalizeNames(marketName, req.getAliases());
        Long userId = dataScopeSupport.loginUserId();
        // 同 user_id 下超市名与别名不允许跨卡重复（双向检查）
        List<ReceiptMarketCardInfo> conflicts = cardMapper.findByUserAndNames(userId, candidateNames);
        if (conflicts != null && !conflicts.isEmpty()) {
            throw SystemException.param("超市名或别名已存在其他卡片：" + candidateNames);
        }
        LocalDateTime now = DateUtils.now();
        Long orgId = dataScopeSupport.loginOrgId(dataScopeSupport.requireLoginUser());
        BigDecimal initBalance = hasCard == 1 ? scale2(req.getAmount() == null ? ZERO : req.getAmount()) : null;
        if (initBalance != null && initBalance.signum() < 0) {
            throw SystemException.param("初始余额不能为负数");
        }

        ReceiptMarketCardInfo card = new ReceiptMarketCardInfo();
        card.setOrgId(orgId)
                .setUserId(userId)
                .setMarketName(marketName)
                .setAliases(String.join(",", candidateNames.stream()
                        .filter(n -> !marketName.equals(n)).toList()))
                .setHasCard(hasCard)
                .setCurrentBalance(initBalance)
                .setStatus("1")
                .setRemark(req.getRemark());
        ReceiptEntitySupport.init(card, userId, now);
        cardMapper.insert(card);

        if (hasCard == 1) {
            writeTxn(card, ReceiptConstants.TXN_TYPE_INIT, initBalance, initBalance,
                    null, now, "初始余额", userId);
        }
        return toVo(card);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MarketCardVo recharge(Long cardId, MarketCardReq req) {
        if (req == null || req.getAmount() == null || scale2(req.getAmount()).signum() <= 0) {
            throw SystemException.param("充值金额必须大于 0");
        }
        BigDecimal amount = scale2(req.getAmount());
        Long userId = dataScopeSupport.loginUserId();
        ReceiptMarketCardInfo locked = requireCardForWrite(cardId, userId);
        BigDecimal after = scale2(locked.getCurrentBalance() == null ? ZERO : locked.getCurrentBalance()).add(amount);
        LocalDateTime now = DateUtils.now();
        cardMapper.updateBalance(locked.getId(), userId, after, userId, now);
        writeTxn(locked, ReceiptConstants.TXN_TYPE_RECHARGE, amount, after, null, now,
                req.getRemark(), userId);
        locked.setCurrentBalance(after);
        return toVo(locked);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MarketCardVo adjust(Long cardId, MarketCardReq req) {
        if (req == null || req.getAmount() == null) {
            throw SystemException.param("校正后目标余额不能为空");
        }
        BigDecimal target = scale2(req.getAmount());
        if (target.signum() < 0) {
            throw SystemException.param("校正后目标余额不能为负数");
        }
        Long userId = dataScopeSupport.loginUserId();
        ReceiptMarketCardInfo locked = requireCardForWrite(cardId, userId);
        BigDecimal before = scale2(locked.getCurrentBalance() == null ? ZERO : locked.getCurrentBalance());
        BigDecimal delta = target.subtract(before);
        LocalDateTime now = DateUtils.now();
        cardMapper.updateBalance(locked.getId(), userId, target, userId, now);
        writeTxn(locked, ReceiptConstants.TXN_TYPE_ADJUST, delta, target, null, now,
                StringUtils.hasText(req.getRemark()) ? req.getRemark() : "余额手工校正", userId);
        locked.setCurrentBalance(target);
        return toVo(locked);
    }

    @Override
    public List<MarketCardTxnVo> listTxns(Long cardId) {
        ReceiptMarketCardInfo card = cardMapper.getScoped(cardId);
        dataScopeSupport.assertAccessible(card == null ? null : card.getUserId(),
                card == null ? null : card.getOrgId(), "超市购物卡");
        return txnMapper.listByCard(cardId);
    }

    @Override
    public MarketCardVo getCard(Long cardId) {
        ReceiptMarketCardInfo card = cardMapper.getScoped(cardId);
        dataScopeSupport.assertAccessible(card == null ? null : card.getUserId(),
                card == null ? null : card.getOrgId(), "超市购物卡");
        return card == null ? null : toVo(card);
    }

    @Override
    public boolean hasCardDeduction(Long receiptId) {
        List<ReceiptMarketCardTxnInfo> txns = txnMapper.findByReceiptId(receiptId);
        if (txns == null || txns.isEmpty()) {
            return false;
        }
        return txns.stream()
                .map(ReceiptMarketCardTxnInfo::getAmount)
                .filter(java.util.Objects::nonNull)
                .reduce(ZERO, BigDecimal::add)
                .signum() < 0;
    }

    @Override
    public ReceiptMarketCardInfo resolveMarketCard(String marketName, Long userId) {
        if (!StringUtils.hasText(marketName)) {
            return null;
        }
        List<ReceiptMarketCardInfo> matches = cardMapper.findByUserAndNames(userId,
                List.of(marketName.trim()));
        if (matches == null || matches.size() != 1) {
            return null;
        }
        return matches.get(0);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY, rollbackFor = Exception.class)
    public boolean applyCardTxn(Long cardId, Long userId, String txnType, BigDecimal delta,
                                Long receiptId, String remark) {
        ReceiptMarketCardInfo locked = requireCardForWrite(cardId, userId);
        if (locked.getHasCard() == null || locked.getHasCard() != 1) {
            throw SystemException.param("现金超市不支持卡余额变动");
        }
        BigDecimal before = scale2(locked.getCurrentBalance() == null ? ZERO : locked.getCurrentBalance());
        BigDecimal after = scale2(before.add(delta));
        if (after.signum() < 0) {
            log.info("超市卡余额不足，挂起不扣卡：cardId={}, before={}, delta={}", cardId, before, delta);
            return false;
        }
        LocalDateTime now = DateUtils.now();
        cardMapper.updateBalance(cardId, userId, after, userId, now);
        writeTxn(locked, txnType, scale2(delta), after, receiptId, now, remark, userId);
        return true;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY, rollbackFor = Exception.class)
    public BigDecimal reverseCardTxnsForReceipt(Long receiptId, Long userId, String remark) {
        List<ReceiptMarketCardTxnInfo> txns = txnMapper.findByReceiptId(receiptId);
        if (txns == null || txns.isEmpty()) {
            return ZERO;
        }
        BigDecimal net = txns.stream()
                .map(ReceiptMarketCardTxnInfo::getAmount)
                .filter(java.util.Objects::nonNull)
                .reduce(ZERO, BigDecimal::add);
        if (net.signum() >= 0) {
            return ZERO;
        }
        BigDecimal refund = scale2(net.negate());
        Long cardId = txns.get(0).getMarketCardId();
        ReceiptMarketCardInfo locked = requireCardForWrite(cardId, userId);
        BigDecimal before = scale2(locked.getCurrentBalance() == null ? ZERO : locked.getCurrentBalance());
        BigDecimal after = scale2(before.add(refund));
        LocalDateTime now = DateUtils.now();
        cardMapper.updateBalance(cardId, userId, after, userId, now);
        writeTxn(locked, ReceiptConstants.TXN_TYPE_REVERSE, refund, after, receiptId, now, remark, userId);
        return refund;
    }

    private ReceiptMarketCardInfo requireCardForWrite(Long cardId, Long userId) {
        if (cardId == null) {
            throw SystemException.param("超市卡ID不能为空");
        }
        ReceiptMarketCardInfo card = cardMapper.lockById(cardId);
        dataScopeSupport.assertAccessible(card == null ? null : card.getUserId(),
                card == null ? null : card.getOrgId(), "超市购物卡");
        if (card == null || !userId.equals(card.getUserId())) {
            throw com.alex.common.exception.UserException.forbidden("无权操作该超市购物卡");
        }
        return card;
    }

    private void writeTxn(ReceiptMarketCardInfo card, String txnType, BigDecimal amount,
                          BigDecimal balanceAfter, Long receiptId, LocalDateTime txnTime,
                          String remark, Long operator) {
        ReceiptMarketCardTxnInfo txn = new ReceiptMarketCardTxnInfo();
        txn.setOrgId(card.getOrgId())
                .setUserId(card.getUserId())
                .setMarketCardId(card.getId())
                .setTxnType(txnType)
                .setAmount(scale2(amount))
                .setBalanceAfter(scale2(balanceAfter))
                .setReceiptId(receiptId)
                .setTxnTime(txnTime)
                .setRemark(remark);
        ReceiptEntitySupport.init(txn, operator, txnTime);
        txnMapper.insert(txn);
    }

    private List<String> normalizeNames(String marketName, String aliases) {
        Set<String> names = new java.util.LinkedHashSet<>();
        names.add(marketName.trim());
        if (StringUtils.hasText(aliases)) {
            Arrays.stream(aliases.replace('，', ',').split(","))
                    .map(String::trim)
                    .filter(StringUtils::hasText)
                    .forEach(names::add);
        }
        return new ArrayList<>(names);
    }

    private static BigDecimal scale2(BigDecimal value) {
        return value == null ? ZERO : value.setScale(2, RoundingMode.HALF_UP);
    }

    private MarketCardVo toVo(ReceiptMarketCardInfo entity) {
        MarketCardVo vo = new MarketCardVo();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}
