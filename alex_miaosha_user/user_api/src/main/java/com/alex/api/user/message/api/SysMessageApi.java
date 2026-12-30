package com.alex.api.user.message.api;

import com.alex.api.user.message.config.InternalMessageFeignConfig;
import com.alex.api.user.message.vo.SysMessageInfoVo;
import com.alex.base.common.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 系统消息中心内部写入契约（供各业务微服务无登录态批量提交提醒）
 */
@FeignClient(contextId = "sysMessageApi",
        name = "alex-user-${spring.profiles.active:dev}",
        path = "${api.version:/api/v1}/internal/sys-message-info",
        configuration = InternalMessageFeignConfig.class)
public interface SysMessageApi {

    @PostMapping("/batch-publish")
    Result<Integer> batchPublish(@RequestBody List<SysMessageInfoVo> messages);
}
