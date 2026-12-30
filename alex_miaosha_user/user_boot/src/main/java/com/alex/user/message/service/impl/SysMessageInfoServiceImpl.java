package com.alex.user.message.service.impl;

import com.alex.api.user.message.vo.SysMessageInfoVo;
import com.alex.api.user.message.vo.SysMessageSummaryVo;
import com.alex.api.user.userInfo.vo.TUserVo;
import com.alex.common.exception.SystemException;
import com.alex.common.exception.UserException;
import com.alex.common.utils.date.DateUtils;
import com.alex.common.utils.string.StringUtils;
import com.alex.user.message.entity.SysMessageInfo;
import com.alex.user.message.mapper.SysMessageInfoMapper;
import com.alex.user.message.service.SysMessageInfoService;
import com.alex.user.message.service.UserNoticeConfigService;
import com.alex.user.message.support.MessageDataScopeSupport;
import com.alex.user.message.wechat.service.WeChatService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import static com.alex.api.user.message.MessageConstants.*;

/**
 * 系统消息中心服务实现（站内信读写、通知偏好与微信提醒渠道）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysMessageInfoServiceImpl extends ServiceImpl<SysMessageInfoMapper, SysMessageInfo>
        implements SysMessageInfoService {

    private final MessageDataScopeSupport scopeSupport;
    private final UserNoticeConfigService userNoticeConfigService;
    private final WeChatService weChatService;

    private final AtomicBoolean tableChecked = new AtomicBoolean(false);

    private void ensureTableInitialized() {
        if (tableChecked.compareAndSet(false, true)) {
            try {
                baseMapper.ensureTableExists();
            } catch (Exception e) {
                log.warn("自动检查或创建 sys_message_info_t 表失败，将继续使用已有表结构: {}", e.getMessage());
            }
        }
    }

    @Override
    public int batchPublish(List<SysMessageInfoVo> messages) {
        ensureTableInitialized();
        if (messages == null || messages.isEmpty()) {
            return 0;
        }
        List<SysMessageInfo> entities = new ArrayList<>(messages.size());
        Set<String> dedupKeys = new HashSet<>();
        for (SysMessageInfoVo vo : messages) {
            if (vo == null || StringUtils.isBlank(vo.getDedupKey())) {
                continue;
            }
            SysMessageInfo entity = new SysMessageInfo();
            BeanUtils.copyProperties(vo, entity);
            entities.add(entity);
            dedupKeys.add(entity.getDedupKey());
        }
        if (entities.isEmpty()) {
            return 0;
        }
        List<String> existingKeys = baseMapper.selectExistingDedupKeys(dedupKeys);
        Set<String> existingSet = existingKeys == null ? Collections.emptySet() : new HashSet<>(existingKeys);

        int inserted = 0;
        for (SysMessageInfo entity : entities) {
            if (existingSet.contains(entity.getDedupKey())) {
                continue;
            }
            if (userNoticeConfigService != null && !userNoticeConfigService.isInternalEnabled(entity.getUserId(), entity.getBizType())) {
                log.debug("用户 [{}] 关闭了 [{}] 站内信接收，跳过入库", entity.getUserId(), entity.getBizType());
                notifyWeChatSafely(entity);
                continue;
            }
            try {
                baseMapper.insert(entity);
                inserted++;
                notifyWeChatSafely(entity);
            } catch (Exception e) {
                log.debug("跳过重复提醒 dedupKey={}: {}", entity.getDedupKey(), e.getMessage());
            }
        }
        return inserted;
    }

    private void notifyWeChatSafely(SysMessageInfo entity) {
        if (weChatService == null || entity == null || MSG_TYPE_SYSTEM.equals(entity.getMsgType())) {
            return;
        }
        if (userNoticeConfigService != null && !userNoticeConfigService.isWechatEnabled(entity.getUserId(), entity.getBizType())) {
            log.debug("用户 [{}] 关闭了 [{}] 微信通知，跳过微信模板消息推送", entity.getUserId(), entity.getBizType());
            return;
        }
        // 猫超卡在 AccountRecordNoticeJob 中已有汇总微信提醒，此处聚焦礼尚往来事件、消费券到期与预付卡到期
        if (BIZ_TYPE_ACCOUNT_RECORD.equals(entity.getBizType())) {
            return;
        }
        String remindType;
        if (BIZ_TYPE_GIFT_EVENT.equals(entity.getBizType())) {
            remindType = "礼尚往来事件";
        } else if (BIZ_TYPE_GIFT_RETURN.equals(entity.getBizType())) {
            remindType = "人情回礼备忘";
        } else if (BIZ_TYPE_COUPON.equals(entity.getBizType())) {
            remindType = "消费券到期";
        } else if (BIZ_TYPE_PREPAID_CARD.equals(entity.getBizType())) {
            remindType = "消费卡到期";
        } else {
            remindType = "到期提醒";
        }

        String stageText;
        if (BIZ_TYPE_GIFT_RETURN.equals(entity.getBizType())) {
            stageText = "礼金盈余待回";
        } else if (SUB_TYPE_D_DAY.equals(entity.getSubType())) {
            stageText = BIZ_TYPE_GIFT_EVENT.equals(entity.getBizType()) ? "今日举行" : "今日到期";
        } else if (SUB_TYPE_D_MINUS_1.equals(entity.getSubType())) {
            stageText = BIZ_TYPE_GIFT_EVENT.equals(entity.getBizType()) ? "明日举行" : "明日到期(剩1天)";
        } else {
            stageText = "临期提醒(3天内)";
        }

        try {
            weChatService.sendRemindTemplateMessage(entity.getTitle(), stageText, remindType);
        } catch (Exception e) {
            log.warn("发送微信模板消息提醒失败(不影响站内信入库) title={}, error={}", entity.getTitle(), e.getMessage());
        }
    }

    @Override
    public SysMessageSummaryVo getSummary() {
        ensureTableInitialized();
        TUserVo user = scopeSupport.requireLoginUser();
        Long userId = user.getId();
        Long orgId = scopeSupport.loginOrgId(user);

        List<SysMessageInfoVo> unreadList = baseMapper.selectUnreadList(userId, orgId);
        long systemUnread = 0L;
        long giftEventUnread = 0L;
        long giftReturnUnread = 0L;
        long couponExpireUnread = 0L;
        long cardExpireUnread = 0L;

        if (unreadList != null) {
            for (SysMessageInfoVo item : unreadList) {
                if (item == null || item.getMsgType() == null) {
                    continue;
                }
                if (MSG_TYPE_GIFT_EVENT.equals(item.getMsgType())) {
                    giftEventUnread++;
                } else if (MSG_TYPE_GIFT_RETURN.equals(item.getMsgType())) {
                    giftReturnUnread++;
                } else if (MSG_TYPE_COUPON_EXPIRE.equals(item.getMsgType())) {
                    couponExpireUnread++;
                } else if (MSG_TYPE_CARD_EXPIRE.equals(item.getMsgType())) {
                    cardExpireUnread++;
                } else {
                    systemUnread++;
                }
            }
        }

        long total = systemUnread + giftEventUnread + giftReturnUnread + couponExpireUnread + cardExpireUnread;
        return new SysMessageSummaryVo()
                .setUnreadTotal(total)
                .setSystemUnread(systemUnread)
                .setGiftEventUnread(giftEventUnread)
                .setGiftReturnUnread(giftReturnUnread)
                .setCouponExpireUnread(couponExpireUnread)
                .setCardExpireUnread(cardExpireUnread);
    }

    @Override
    public Page<SysMessageInfoVo> getPage(Long pageNum, Long pageSize, SysMessageInfoVo query) {
        ensureTableInitialized();
        long current = pageNum == null || pageNum < 1 ? 1L : pageNum;
        long size = pageSize == null || pageSize < 1 ? 10L : pageSize;
        TUserVo user = scopeSupport.requireLoginUser();
        Page<SysMessageInfoVo> page = new Page<>(current, size);
        return baseMapper.getPage(page, query == null ? new SysMessageInfoVo() : query, user.getId(), scopeSupport.loginOrgId(user));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean markRead(Long id) {
        ensureTableInitialized();
        if (id == null) {
            throw SystemException.param("消息ID不能为空");
        }
        SysMessageInfo entity = baseMapper.selectById(id);
        assertMessageAccessible(entity);
        if (Integer.valueOf(1).equals(entity.getReadStatus())) {
            return true;
        }
        entity.setReadStatus(1)
                .setReadTime(DateUtils.now());
        return baseMapper.updateById(entity) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer markAllRead(String msgType) {
        ensureTableInitialized();
        TUserVo user = scopeSupport.requireLoginUser();
        return baseMapper.markAllRead(user.getId(), scopeSupport.loginOrgId(user), msgType, DateUtils.now());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SysMessageInfoVo publishSystemMessage(SysMessageInfoVo vo) {
        ensureTableInitialized();
        if (vo == null || vo.getTitle() == null || vo.getContent() == null) {
            throw SystemException.param("消息标题和正文不能为空");
        }
        String title = vo.getTitle().trim();
        String content = vo.getContent().trim();
        if (StringUtils.isEmpty(title) || StringUtils.isEmpty(content)) {
            throw SystemException.param("消息标题和正文不能为空");
        }
        if (title.length() > 200) {
            throw SystemException.param("消息标题长度不能超过200个字符");
        }
        if (content.length() > 1000) {
            throw SystemException.param("消息正文长度不能超过1000个字符");
        }

        TUserVo user = scopeSupport.requireLoginUser();
        boolean isSuper = scopeSupport.isSuper(user);
        Long targetUserId;
        Long targetOrgId;
        if (isSuper) {
            targetUserId = vo.getUserId() != null ? vo.getUserId() : user.getId();
            targetOrgId = vo.getOrgId() != null ? vo.getOrgId() : scopeSupport.loginOrgId(user);
        } else {
            targetUserId = user.getId();
            targetOrgId = scopeSupport.loginOrgId(user);
        }
        String msgType = StringUtils.isNotEmpty(vo.getMsgType()) ? vo.getMsgType() : MSG_TYPE_SYSTEM;
        String subType = StringUtils.isNotEmpty(vo.getSubType()) ? vo.getSubType() : SUB_TYPE_ANNOUNCE;
        String priority = StringUtils.isNotEmpty(vo.getPriority()) ? vo.getPriority() : PRIORITY_NORMAL;

        SysMessageInfo entity = new SysMessageInfo()
                .setUserId(targetUserId)
                .setOrgId(targetOrgId)
                .setMsgType(msgType)
                .setSubType(subType)
                .setPriority(priority)
                .setTitle(title)
                .setContent(content)
                .setBizId(vo.getBizId())
                .setBizType(StringUtils.isNotEmpty(vo.getBizType()) ? vo.getBizType() : BIZ_TYPE_SYSTEM)
                .setJumpUrl(vo.getJumpUrl())
                .setReadStatus(0)
                .setRemindDate(DateUtils.now().toLocalDate());

        baseMapper.insert(entity);
        SysMessageInfoVo result = new SysMessageInfoVo();
        BeanUtils.copyProperties(entity, result);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteMessages(String ids) {
        ensureTableInitialized();
        if (StringUtils.isBlank(ids)) {
            throw SystemException.param("删除的消息ID不能为空");
        }
        String[] tokens = ids.split(",", -1);
        List<Long> idList = new ArrayList<>();
        for (String token : tokens) {
            String trimmed = token.trim();
            if (trimmed.isEmpty()) {
                throw SystemException.param("删除消息ID格式不正确");
            }
            try {
                idList.add(Long.valueOf(trimmed));
            } catch (NumberFormatException e) {
                throw SystemException.param("删除消息ID格式不正确");
            }
        }
        if (idList.isEmpty()) {
            throw SystemException.param("删除的消息ID不能为空");
        }
        List<Long> deletableIds = new ArrayList<>(idList.size());
        for (Long id : idList) {
            SysMessageInfo entity = baseMapper.selectById(id);
            if (entity != null) {
                assertMessageAccessible(entity);
                deletableIds.add(id);
            }
        }
        if (deletableIds.isEmpty()) {
            return true;
        }
        return removeBatchByIds(deletableIds);
    }

    private void assertMessageAccessible(SysMessageInfo entity) {
        if (entity == null || Integer.valueOf(1).equals(entity.getIsDelete())) {
            throw SystemException.param("消息不存在或已被删除");
        }
        TUserVo user = scopeSupport.requireLoginUser();
        if (scopeSupport.isSuper(user)) {
            return;
        }
        Long currentUserId = user.getId();
        Long currentOrgId = scopeSupport.loginOrgId(user);
        if (entity.getUserId() != null && entity.getUserId() > 0L) {
            if (entity.getUserId().equals(currentUserId)) {
                return;
            }
            throw UserException.forbidden("无权操作他人的消息通知");
        }
        if (entity.getOrgId() == null || entity.getOrgId() == 0L || entity.getOrgId().equals(currentOrgId)) {
            return;
        }
        throw UserException.forbidden("无权操作其他机构的消息通知");
    }
}
