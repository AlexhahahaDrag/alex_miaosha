package com.alex.user.message.service;

import com.alex.api.user.message.vo.SysMessageInfoVo;
import com.alex.api.user.message.vo.SysMessageSummaryVo;
import com.alex.user.message.entity.SysMessageInfo;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 系统消息中心服务接口
 */
public interface SysMessageInfoService extends IService<SysMessageInfo> {

    /**
     * 供各业务微服务无登录态批量提交提醒消息（基于 dedupKey 幂等去重）
     *
     * @return 本次新入库的消息条数
     */
    int batchPublish(List<SysMessageInfoVo> messages);

    /**
     * 获取当前用户未读消息统计汇总（纯查询，不隐式触发全表扫描）
     */
    SysMessageSummaryVo getSummary();

    /**
     * 分页查询消息列表（纯查询，不隐式触发全表扫描）
     */
    Page<SysMessageInfoVo> getPage(Long pageNum, Long pageSize, SysMessageInfoVo query);

    /**
     * 标记单条消息已读
     */
    Boolean markRead(Long id);

    /**
     * 一键全部标为已读（可按消息大类过滤）
     */
    Integer markAllRead(String msgType);

    /**
     * 发布系统通知或自定义提醒
     */
    SysMessageInfoVo publishSystemMessage(SysMessageInfoVo vo);

    /**
     * 批量删除消息（逗号分隔 ID）
     */
    Boolean deleteMessages(String ids);
}
