package com.alex.finance.accountRecordInfo.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.alex.api.finance.vo.accountRecordInfo.AccountCountInfoVo;
import com.alex.api.finance.vo.accountRecordInfo.AccountRecordInfoVo;
import com.alex.common.utils.string.StringUtils;
import com.alex.finance.accountRecordInfo.entity.AccountRecordInfo;
import com.alex.finance.accountRecordInfo.mapper.AccountRecordInfoMapper;
import com.alex.finance.accountRecordInfo.service.AccountRecordInfoService;
import com.alex.finance.config.AccountNoticeProperties;
import com.alex.finance.wechat.service.WeChatService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * <p>
 * description:  服务实现类
 * author:       alex
 * createDate:   2023-04-08 16:27:39
 * version:      1.0.0
 */
@Service
@RequiredArgsConstructor
public class AccountRecordInfoServiceImp extends ServiceImpl<AccountRecordInfoMapper, AccountRecordInfo> implements AccountRecordInfoService {

    private final AccountRecordInfoMapper accountRecordInfoMapper;

    private final AccountNoticeProperties accountNoticeProperties;

    private final WeChatService weChatService;

    @Override
    public Page<AccountRecordInfoVo> getPage(Long pageNum, Long pageSize, AccountRecordInfoVo accountRecordInfoVo) {
        Page<AccountRecordInfoVo> page = new Page<>(pageNum == null ? 1 : pageNum, pageSize == null ? 10 : pageSize);
        return accountRecordInfoMapper.getPage(page, accountRecordInfoVo);
    }

    @Override
    public AccountRecordInfoVo queryAccountRecordInfo(String id) {
        return accountRecordInfoMapper.queryAccountRecordInfo(id);
    }

    @Override
    public Boolean addAccountRecordInfo(AccountRecordInfoVo accountRecordInfoVo) {
        AccountRecordInfo accountRecordInfo = new AccountRecordInfo();
        BeanUtil.copyProperties(accountRecordInfoVo, accountRecordInfo);
        accountRecordInfoMapper.insert(accountRecordInfo);
        return true;
    }

    @Override
    public Boolean updateAccountRecordInfo(AccountRecordInfoVo accountRecordInfoVo) {
        AccountRecordInfo accountRecordInfo = new AccountRecordInfo();
        BeanUtil.copyProperties(accountRecordInfoVo, accountRecordInfo);
        accountRecordInfoMapper.updateById(accountRecordInfo);
        return true;
    }

    @Override
    public Boolean deleteAccountRecordInfo(String ids) {
        if(StringUtils.isEmpty(ids)) {
            return true;
        }
        List<String> idArr = Arrays.asList(ids.split(","));
        accountRecordInfoMapper.deleteByIds(idArr);
        return true;
    }

    @Override
    public List<AccountCountInfoVo> queryRemindRecordInfo(Integer dif) {
        if (dif == null) {
            dif = accountNoticeProperties.getDifDay();
        }
        List<AccountCountInfoVo> list = accountRecordInfoMapper.queryRemindRecordInfo(dif);
        if (list == null || list.isEmpty()) {
            return null;
        }
        //发送微信消息提醒
        for(AccountCountInfoVo cur : list) {
            try {
                weChatService.sentMessage(cur.getAccountName(), cur.getNum());
            } catch (WxErrorException e) {
                log.error("发送微信账号到期提醒失败, 账号: " + cur.getAccountName(), e);
            }
        }
        return list;
    }
}
