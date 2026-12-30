package com.alex.finance.reminder;

import com.alex.api.finance.cpnCouponInfo.vo.CpnCouponInfoVo;
import com.alex.api.finance.prepaidCardInfoT.vo.PrepaidCardInfoTVo;
import com.alex.api.user.message.MessageConstants;
import com.alex.api.user.message.api.SysMessageApi;
import com.alex.api.user.message.vo.SysMessageInfoVo;
import com.alex.base.common.Result;
import com.alex.common.utils.date.DateUtils;
import com.alex.finance.accountRecordInfo.entity.AccountRecordInfo;
import com.alex.finance.accountRecordInfo.mapper.AccountRecordInfoMapper;
import com.alex.finance.cpnCouponInfo.mapper.CpnCouponInfoMapper;
import com.alex.finance.finance.entity.FinanceBudgetInfo;
import com.alex.finance.finance.entity.FinanceInfo;
import com.alex.finance.finance.mapper.FinanceBudgetInfoMapper;
import com.alex.finance.finance.mapper.FinanceInfoMapper;
import com.alex.finance.gift.event.entity.GiftEventInfo;
import com.alex.finance.gift.event.mapper.GiftEventInfoMapper;
import com.alex.finance.gift.person.entity.GiftPersonInfo;
import com.alex.finance.gift.person.mapper.GiftPersonInfoMapper;
import com.alex.finance.gift.record.entity.GiftRecordInfo;
import com.alex.finance.gift.record.mapper.GiftRecordInfoMapper;
import com.alex.finance.prepaidCardInfoT.mapper.PrepaidCardInfoTMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

/**
 * 财务侧提醒采集与系统消息中心投递契约测试
 */
class ReminderCollectServiceTest {

    private GiftEventInfoMapper giftEventInfoMapper;
    private CpnCouponInfoMapper cpnCouponInfoMapper;
    private AccountRecordInfoMapper accountRecordInfoMapper;
    private PrepaidCardInfoTMapper prepaidCardInfoTMapper;
    private GiftRecordInfoMapper giftRecordInfoMapper;
    private GiftPersonInfoMapper giftPersonInfoMapper;
    private FinanceBudgetInfoMapper financeBudgetInfoMapper;
    private FinanceInfoMapper financeInfoMapper;
    private SysMessageApi sysMessageApi;
    private ReminderCollectService service;

    @BeforeEach
    void setUp() {
        giftEventInfoMapper = mock(GiftEventInfoMapper.class);
        cpnCouponInfoMapper = mock(CpnCouponInfoMapper.class);
        accountRecordInfoMapper = mock(AccountRecordInfoMapper.class);
        prepaidCardInfoTMapper = mock(PrepaidCardInfoTMapper.class);
        giftRecordInfoMapper = mock(GiftRecordInfoMapper.class);
        giftPersonInfoMapper = mock(GiftPersonInfoMapper.class);
        financeBudgetInfoMapper = mock(FinanceBudgetInfoMapper.class);
        financeInfoMapper = mock(FinanceInfoMapper.class);
        sysMessageApi = mock(SysMessageApi.class);
        when(sysMessageApi.batchPublish(anyList())).thenAnswer(invocation -> {
            List<SysMessageInfoVo> messages = invocation.getArgument(0);
            return Result.success(messages.size());
        });
        service = new ReminderCollectService(
                giftEventInfoMapper,
                cpnCouponInfoMapper,
                accountRecordInfoMapper,
                prepaidCardInfoTMapper,
                giftRecordInfoMapper,
                giftPersonInfoMapper,
                financeBudgetInfoMapper,
                financeInfoMapper,
                sysMessageApi
        );
    }

    private List<SysMessageInfoVo> capturePublished() {
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<SysMessageInfoVo>> captor = ArgumentCaptor.forClass(List.class);
        verify(sysMessageApi, times(1)).batchPublish(captor.capture());
        return captor.getValue();
    }

    @Test
    @DisplayName("executeRemindJob：无登录态后台巡检应扫描礼金事件、消费券、猫超卡与预付卡并批量投递消息中心")
    void testExecuteRemindJobWithoutLoginContext() {
        LocalDateTime now = DateUtils.now();

        GiftEventInfo todayEvent = new GiftEventInfo()
                .setUserId(2002L)
                .setOrgId(8001L)
                .setEventName("张三婚礼")
                .setEventType("婚礼")
                .setEventTime(now);
        todayEvent.setId(501L);

        GiftEventInfo tomorrowEvent = new GiftEventInfo()
                .setUserId(3003L)
                .setOrgId(8002L)
                .setEventName("李四乔迁")
                .setEventType("乔迁")
                .setEventTime(now.plusDays(1));
        tomorrowEvent.setId(502L);
        when(giftEventInfoMapper.selectList(any())).thenReturn(Arrays.asList(todayEvent, tomorrowEvent));

        CpnCouponInfoVo validCoupon = new CpnCouponInfoVo()
                .setCouponName("京东满100减20券")
                .setRemainingQuantity(2)
                .setUnitValue(new BigDecimal("20"))
                .setEndDate(now.plusDays(1));
        validCoupon.setId(601L);
        validCoupon.setCreator(2002L);
        when(cpnCouponInfoMapper.getList(any())).thenReturn(Collections.singletonList(validCoupon));

        AccountRecordInfo tmallCard = new AccountRecordInfo()
                .setId(701L)
                .setName("天猫超市享淘卡")
                .setAmount(new BigDecimal("88.50"))
                .setAccount("13800000000")
                .setAvliDate(now.plusDays(2));
        when(accountRecordInfoMapper.selectList(any())).thenReturn(Collections.singletonList(tmallCard));

        PrepaidCardInfoTVo activeCard = new PrepaidCardInfoTVo()
                .setCardName("盒马礼品卡")
                .setUserId(3003L)
                .setCurrentBalance(new BigDecimal("150.00"))
                .setExpireDate(now);
        activeCard.setId(801L);
        when(prepaidCardInfoTMapper.getList(any())).thenReturn(Collections.singletonList(activeCard));

        int count = service.executeRemindJob();
        assertEquals(5, count);

        List<SysMessageInfoVo> inserted = capturePublished();
        assertEquals(5, inserted.size());

        SysMessageInfoVo giftMsg1 = inserted.stream()
                .filter(m -> "501".equals(m.getBizId()))
                .findFirst().orElseThrow(AssertionError::new);
        assertEquals(2002L, giftMsg1.getUserId());
        assertEquals(8001L, giftMsg1.getOrgId());
        assertEquals(MessageConstants.SUB_TYPE_D_DAY, giftMsg1.getSubType());

        SysMessageInfoVo giftMsg2 = inserted.stream()
                .filter(m -> "502".equals(m.getBizId()))
                .findFirst().orElseThrow(AssertionError::new);
        assertEquals(3003L, giftMsg2.getUserId());
        assertEquals(8002L, giftMsg2.getOrgId());
        assertEquals(MessageConstants.SUB_TYPE_D_MINUS_1, giftMsg2.getSubType());
    }

    @Test
    @DisplayName("executeRemindJob：消息中心投递异常时优雅降级，返回 0 且不影响后续调度")
    void testMessageCenterFailureDegradesGracefully() {
        LocalDateTime now = DateUtils.now();
        GiftEventInfo todayEvent = new GiftEventInfo()
                .setUserId(2002L)
                .setOrgId(8001L)
                .setEventName("张三婚礼")
                .setEventTime(now);
        todayEvent.setId(501L);
        when(giftEventInfoMapper.selectList(any())).thenReturn(Collections.singletonList(todayEvent));

        when(sysMessageApi.batchPublish(anyList())).thenThrow(new RuntimeException("user service unavailable"));

        assertEquals(0, service.executeRemindJob());
    }

    @Test
    @DisplayName("executeRemindJob：应过滤远期礼金事件、已核销消费券、远期消费券与空余额预付卡")
    void testExecuteRemindJobBoundaryFiltering() {
        LocalDateTime now = DateUtils.now();

        GiftEventInfo todayEvent = new GiftEventInfo()
                .setUserId(1001L)
                .setEventName("张三婚礼")
                .setEventType("婚礼")
                .setEventTime(now);
        todayEvent.setId(501L);
        GiftEventInfo twoDaysLaterEvent = new GiftEventInfo()
                .setUserId(1001L)
                .setEventName("王五满月")
                .setEventTime(now.plusDays(2));
        twoDaysLaterEvent.setId(503L);
        when(giftEventInfoMapper.selectList(any())).thenReturn(Arrays.asList(todayEvent, twoDaysLaterEvent));

        CpnCouponInfoVo validCoupon = new CpnCouponInfoVo()
                .setCouponName("京东满100减20券")
                .setRemainingQuantity(2)
                .setUnitValue(new BigDecimal("20"))
                .setEndDate(now.plusDays(1));
        validCoupon.setId(601L);
        validCoupon.setCreator(1001L);
        CpnCouponInfoVo redeemedCoupon = new CpnCouponInfoVo()
                .setCouponName("已用完消费券")
                .setRemainingQuantity(0)
                .setEndDate(now);
        redeemedCoupon.setId(602L);
        CpnCouponInfoVo farCoupon = new CpnCouponInfoVo()
                .setCouponName("远期消费券")
                .setRemainingQuantity(1)
                .setEndDate(now.plusDays(5));
        farCoupon.setId(603L);
        when(cpnCouponInfoMapper.getList(any())).thenReturn(Arrays.asList(validCoupon, redeemedCoupon, farCoupon));

        AccountRecordInfo tmallCard = new AccountRecordInfo()
                .setId(701L)
                .setName("天猫超市享淘卡")
                .setAmount(new BigDecimal("88.50"))
                .setAccount("13800000000")
                .setAvliDate(now.plusDays(2));
        when(accountRecordInfoMapper.selectList(any())).thenReturn(Collections.singletonList(tmallCard));

        PrepaidCardInfoTVo activeCard = new PrepaidCardInfoTVo()
                .setCardName("盒马礼品卡")
                .setUserId(1001L)
                .setCurrentBalance(new BigDecimal("150.00"))
                .setExpireDate(now);
        activeCard.setId(801L);
        PrepaidCardInfoTVo zeroCard = new PrepaidCardInfoTVo()
                .setCardName("空余额卡")
                .setUserId(1001L)
                .setCurrentBalance(BigDecimal.ZERO)
                .setExpireDate(now);
        zeroCard.setId(802L);
        when(prepaidCardInfoTMapper.getList(any())).thenReturn(Arrays.asList(activeCard, zeroCard));

        int count = service.executeRemindJob();
        assertEquals(4, count);

        List<SysMessageInfoVo> inserted = capturePublished();
        Set<String> msgTypes = inserted.stream().map(SysMessageInfoVo::getMsgType).collect(Collectors.toSet());
        assertTrue(msgTypes.contains(MessageConstants.MSG_TYPE_GIFT_EVENT));
        assertTrue(msgTypes.contains(MessageConstants.MSG_TYPE_COUPON_EXPIRE));
        assertTrue(msgTypes.contains(MessageConstants.MSG_TYPE_CARD_EXPIRE));
    }

    @Test
    @DisplayName("executeRemindJob：无到期业务数据时不应调用消息中心写入接口")
    void testNoCandidatesSkipsPublish() {
        assertEquals(0, service.executeRemindJob());
        verifyNoInteractions(sysMessageApi);
    }

    @Test
    @DisplayName("executeRemindJob：大额礼金盈余且超180天无互动应生成回礼备忘提醒")
    void testCollectGiftReturnImbalanceReminder() {
        GiftRecordInfo r1 = new GiftRecordInfo()
                .setUserId(1001L)
                .setGiverPersonId(888L)
                .setDirection("RECEIVE")
                .setAmount(new BigDecimal("2000.00"))
                .setPayTime(DateUtils.now().minusDays(200));
        GiftRecordInfo r2 = new GiftRecordInfo()
                .setUserId(1001L)
                .setReceiverPersonId(888L)
                .setDirection("GIVE")
                .setAmount(new BigDecimal("500.00"))
                .setPayTime(DateUtils.now().minusDays(190));
        when(giftRecordInfoMapper.selectList(null)).thenReturn(Arrays.asList(r1, r2));

        GiftPersonInfo person = new GiftPersonInfo()
                .setPersonName("二舅")
                .setRelationType("亲戚");
        when(giftPersonInfoMapper.selectById(888L)).thenReturn(person);

        assertTrue(service.executeRemindJob() >= 1);

        List<SysMessageInfoVo> inserted = capturePublished();
        assertEquals(1, inserted.size());
        SysMessageInfoVo msg = inserted.get(0);
        assertEquals(MessageConstants.MSG_TYPE_GIFT_RETURN, msg.getMsgType());
        assertEquals(MessageConstants.SUB_TYPE_IMBALANCE, msg.getSubType());
        assertEquals("888", msg.getBizId());
        assertTrue(msg.getTitle().contains("二舅"));
        assertTrue(msg.getContent().contains("1500"));
        assertEquals(MessageConstants.JUMP_GIFT_ANALYSIS, msg.getJumpUrl());
    }

    @Test
    @DisplayName("executeRemindJob：零花钱预算月度超支应准确生成 BUDGET_OVER 强提醒消息")
    void testCollectBudgetOverReminder() {
        String currentMonth = DateUtils.FORMATTER_YYYY_MM.format(DateUtils.now());

        FinanceBudgetInfo budget = new FinanceBudgetInfo()
                .setOrgId(2001L)
                .setBelongTo(1001L)
                .setBudgetMonth(currentMonth)
                .setBudgetAmount(new BigDecimal("1000.00"))
                .setCategoryCodes("c1,c2");
        budget.setId(9901L);
        when(financeBudgetInfoMapper.selectList(null)).thenReturn(Collections.singletonList(budget));

        FinanceInfo expense1 = new FinanceInfo()
                .setBelongTo(1001L)
                .setTypeCode("c1")
                .setIncomeAndExpenses("expense")
                .setAmount(new BigDecimal("800.00"))
                .setInfoDate(DateUtils.now())
                .setIsValid("1");
        FinanceInfo expense2 = new FinanceInfo()
                .setBelongTo(1001L)
                .setTypeCode("c2")
                .setIncomeAndExpenses("expense")
                .setAmount(new BigDecimal("500.00"))
                .setInfoDate(DateUtils.now())
                .setIsValid("1");
        when(financeInfoMapper.selectList(null)).thenReturn(Arrays.asList(expense1, expense2));

        assertTrue(service.executeRemindJob() >= 1);

        List<SysMessageInfoVo> inserted = capturePublished();
        assertEquals(1, inserted.size());
        SysMessageInfoVo msg = inserted.get(0);
        assertEquals(MessageConstants.MSG_TYPE_BUDGET, msg.getMsgType());
        assertEquals(MessageConstants.SUB_TYPE_BUDGET_OVER, msg.getSubType());
        assertEquals(MessageConstants.PRIORITY_HIGH, msg.getPriority());
        assertEquals("9901", msg.getBizId());
        assertTrue(msg.getTitle().contains("预算超支提醒"));
        assertTrue(msg.getContent().contains("300"));
        assertEquals(MessageConstants.JUMP_BUDGET_MANAGE, msg.getJumpUrl());
    }

    @Test
    @DisplayName("executeRemindJob：消息中心返回非成功码时安全返回 0")
    void testNonSuccessResultReturnsZero() {
        GiftEventInfo todayEvent = new GiftEventInfo()
                .setUserId(1001L)
                .setEventName("张三婚礼")
                .setEventTime(DateUtils.now());
        todayEvent.setId(501L);
        when(giftEventInfoMapper.selectList(any())).thenReturn(Collections.singletonList(todayEvent));
        when(sysMessageApi.batchPublish(anyList())).thenReturn(Result.error(com.alex.base.enums.ResultEnum.SYSTEM_ERROR));

        assertEquals(0, service.executeRemindJob());
    }
}
