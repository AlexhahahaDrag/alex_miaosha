package com.alex.user.message;

import com.alex.api.user.message.vo.SysMessageInfoVo;
import com.alex.api.user.message.vo.SysMessageSummaryVo;
import com.alex.api.user.userInfo.vo.TUserVo;
import com.alex.common.exception.SystemException;
import com.alex.user.message.entity.SysMessageInfo;
import com.alex.user.message.mapper.SysMessageInfoMapper;
import com.alex.user.message.service.impl.SysMessageInfoServiceImpl;
import com.alex.user.message.service.impl.UserNoticeConfigServiceImpl;
import com.alex.user.message.support.MessageDataScopeSupport;
import com.alex.user.message.wechat.service.WeChatService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * 系统消息中心核心能力测试：分类汇总、发布校验、批量投递幂等与通知偏好
 */
class SysMessageInfoServiceTest {

    private SysMessageInfoMapper sysMessageInfoMapper;
    private MessageDataScopeSupport scopeSupport;
    private UserNoticeConfigServiceImpl userNoticeConfigService;
    private WeChatService weChatService;
    private SysMessageInfoServiceImpl service;
    private TUserVo currentUser;

    @BeforeEach
    void setUp() {
        sysMessageInfoMapper = mock(SysMessageInfoMapper.class);
        scopeSupport = mock(MessageDataScopeSupport.class);
        userNoticeConfigService = mock(UserNoticeConfigServiceImpl.class);
        weChatService = mock(WeChatService.class);

        service = new SysMessageInfoServiceImpl(scopeSupport, userNoticeConfigService, weChatService);
        ReflectionTestUtils.setField(service, "baseMapper", sysMessageInfoMapper);

        currentUser = new TUserVo();
        currentUser.setId(1001L);
        currentUser.setOrgId(2001L);
        when(scopeSupport.requireLoginUser()).thenReturn(currentUser);
        when(scopeSupport.loginOrgId(currentUser)).thenReturn(2001L);
        when(scopeSupport.isSuper(currentUser)).thenReturn(false);
        when(userNoticeConfigService.isInternalEnabled(any(), any())).thenReturn(true);
        when(userNoticeConfigService.isWechatEnabled(any(), any())).thenReturn(true);
    }

    @Test
    @DisplayName("getSummary：纯查询按消息大类准确汇总未读数量，不触发业务表扫描")
    void testGetSummaryCountsByCategoryWithoutImplicitSync() {
        SysMessageInfoVo m1 = new SysMessageInfoVo().setMsgType("SYSTEM");
        SysMessageInfoVo m2 = new SysMessageInfoVo().setMsgType("GIFT_EVENT");
        SysMessageInfoVo m3 = new SysMessageInfoVo().setMsgType("GIFT_EVENT");
        SysMessageInfoVo m4 = new SysMessageInfoVo().setMsgType("COUPON_EXPIRE");
        SysMessageInfoVo m5 = new SysMessageInfoVo().setMsgType("CARD_EXPIRE");

        when(sysMessageInfoMapper.selectUnreadList(1001L, 2001L))
                .thenReturn(Arrays.asList(m1, m2, m3, m4, m5));

        SysMessageSummaryVo summary = service.getSummary();
        assertEquals(5L, summary.getUnreadTotal());
        assertEquals(1L, summary.getSystemUnread());
        assertEquals(2L, summary.getGiftEventUnread());
        assertEquals(1L, summary.getCouponExpireUnread());
        assertEquals(1L, summary.getCardExpireUnread());
        verify(sysMessageInfoMapper, never()).insert(any(SysMessageInfo.class));
    }

    @Test
    @DisplayName("markRead：他人消息越权标记已读应抛出权限异常")
    void testMarkReadForbiddenForOtherUser() {
        SysMessageInfo otherMsg = new SysMessageInfo().setUserId(9999L).setReadStatus(0);
        otherMsg.setId(9001L);
        when(sysMessageInfoMapper.selectById(9001L)).thenReturn(otherMsg);

        assertThrows(SystemException.class, () -> service.markRead(9001L));
    }

    @Test
    @DisplayName("publishSystemMessage：标题或内容为空应抛出参数异常，合法参数正常入库")
    void testPublishSystemMessageValidationAndSuccess() {
        SysMessageInfoVo emptyTitle = new SysMessageInfoVo().setTitle("  ").setContent("正文");
        assertThrows(SystemException.class, () -> service.publishSystemMessage(emptyTitle));

        SysMessageInfoVo validVo = new SysMessageInfoVo()
                .setTitle("年度账单复盘提醒")
                .setContent("别忘了本周末整理家庭消费券与猫超卡余额")
                .setPriority("HIGH");

        SysMessageInfoVo saved = service.publishSystemMessage(validVo);
        assertEquals("年度账单复盘提醒", saved.getTitle());
        assertEquals("SYSTEM", saved.getMsgType());
        assertEquals("HIGH", saved.getPriority());
        assertEquals(0, saved.getReadStatus());
        verify(sysMessageInfoMapper, times(1)).insert(any(SysMessageInfo.class));
    }

    @Test
    @DisplayName("batchPublish：相同 dedupKey 严格幂等，不重复入库也不重发微信")
    void testBatchPublishIdempotentDedup() throws Exception {
        SysMessageInfoVo msg = new SysMessageInfoVo()
                .setUserId(1001L)
                .setBizType("GIFT_EVENT")
                .setMsgType("GIFT_EVENT")
                .setSubType("D_DAY")
                .setTitle("张三婚礼")
                .setDedupKey("GIFT_EVENT:501:D_DAY:20261230:1001");
        when(sysMessageInfoMapper.selectExistingDedupKeys(anyCollection()))
                .thenReturn(Collections.singletonList(msg.getDedupKey()));

        assertEquals(0, service.batchPublish(Collections.singletonList(msg)));
        verify(sysMessageInfoMapper, never()).insert(any(SysMessageInfo.class));
        verify(weChatService, never()).sendRemindTemplateMessage(anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("batchPublish：用户关闭站内信时跳过入库，但微信通知仍可发送")
    void testBatchPublishRespectsUserInternalDisabled() throws Exception {
        SysMessageInfoVo msg = new SysMessageInfoVo()
                .setUserId(1001L)
                .setBizType("COUPON")
                .setMsgType("COUPON_EXPIRE")
                .setSubType("D_DAY")
                .setTitle("您的消费券今日到期")
                .setDedupKey("COUPON:601:D_DAY:20261230:1001");
        when(sysMessageInfoMapper.selectExistingDedupKeys(anyCollection())).thenReturn(Collections.emptyList());
        when(userNoticeConfigService.isInternalEnabled(1001L, "COUPON")).thenReturn(false);
        when(userNoticeConfigService.isWechatEnabled(1001L, "COUPON")).thenReturn(true);

        assertEquals(0, service.batchPublish(Collections.singletonList(msg)));
        verify(sysMessageInfoMapper, never()).insert(any(SysMessageInfo.class));
        verify(weChatService, times(1)).sendRemindTemplateMessage(anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("batchPublish：用户关闭微信通知时站内信正常入库，微信 never() 调用")
    void testBatchPublishRespectsUserWechatDisabled() throws Exception {
        SysMessageInfoVo msg = new SysMessageInfoVo()
                .setUserId(1001L)
                .setBizType("COUPON")
                .setMsgType("COUPON_EXPIRE")
                .setSubType("D_DAY")
                .setTitle("您的消费券今日到期")
                .setDedupKey("COUPON:601:D_DAY:20261230:1001");
        when(sysMessageInfoMapper.selectExistingDedupKeys(anyCollection())).thenReturn(Collections.emptyList());
        when(userNoticeConfigService.isInternalEnabled(1001L, "COUPON")).thenReturn(true);
        when(userNoticeConfigService.isWechatEnabled(1001L, "COUPON")).thenReturn(false);

        assertEquals(1, service.batchPublish(Collections.singletonList(msg)));
        verify(sysMessageInfoMapper, times(1)).insert(any(SysMessageInfo.class));
        verify(weChatService, never()).sendRemindTemplateMessage(anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("batchPublish：微信推送异常时优雅降级，不影响站内信入库")
    void testWeChatFailureDoesNotRollbackMessageInsert() throws Exception {
        SysMessageInfoVo msg = new SysMessageInfoVo()
                .setUserId(1001L)
                .setBizType("GIFT_EVENT")
                .setMsgType("GIFT_EVENT")
                .setSubType("D_DAY")
                .setTitle("张三婚礼")
                .setDedupKey("GIFT_EVENT:501:D_DAY:20261230:1001");
        when(sysMessageInfoMapper.selectExistingDedupKeys(anyCollection())).thenReturn(Collections.emptyList());
        doThrow(new RuntimeException("WeChat Network Error"))
                .when(weChatService).sendRemindTemplateMessage(anyString(), anyString(), anyString());

        assertEquals(1, service.batchPublish(Collections.singletonList(msg)));
        verify(sysMessageInfoMapper, times(1)).insert(any(SysMessageInfo.class));
    }

    @Test
    @DisplayName("batchPublish：空列表直接返回 0，不触碰数据库")
    void testBatchPublishEmptyInput() {
        assertEquals(0, service.batchPublish(Collections.emptyList()));
        assertEquals(0, service.batchPublish(null));
        verify(sysMessageInfoMapper, never()).insert(any(SysMessageInfo.class));
        verify(sysMessageInfoMapper, never()).selectExistingDedupKeys(anyCollection());
    }

    @Test
    @DisplayName("batchPublish：多条消息按 dedupKey 去重后批量写入")
    void testBatchPublishMultipleMessages() {
        List<SysMessageInfoVo> messages = Arrays.asList(
                new SysMessageInfoVo().setTitle("消息1").setDedupKey("k1").setMsgType("SYSTEM").setBizType("SYSTEM"),
                new SysMessageInfoVo().setTitle("消息2").setDedupKey("k2").setMsgType("SYSTEM").setBizType("SYSTEM")
        );
        when(sysMessageInfoMapper.selectExistingDedupKeys(anyCollection())).thenReturn(Collections.emptyList());

        assertEquals(2, service.batchPublish(messages));
        verify(sysMessageInfoMapper, times(2)).insert(any(SysMessageInfo.class));
    }
}
