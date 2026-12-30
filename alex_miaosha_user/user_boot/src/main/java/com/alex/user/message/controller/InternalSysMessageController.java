package com.alex.user.message.controller;

import com.alex.api.user.message.config.InternalMessageFeignConfig;
import com.alex.api.user.message.vo.SysMessageInfoVo;
import com.alex.base.common.Result;
import com.alex.common.exception.UserException;
import com.alex.user.message.service.SysMessageInfoService;
import com.alex.user.utils.jwt.Audience;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 系统消息中心内部写入入口（供各业务微服务无登录态提交提醒，禁止外部直接调用）
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/internal/sys-message-info")
public class InternalSysMessageController {

    private final SysMessageInfoService sysMessageInfoService;
    private final Audience audience;

    @PostMapping("/batch-publish")
    public Result<Integer> batchPublish(
            @RequestHeader(value = InternalMessageFeignConfig.HEADER_INTERNAL_TOKEN, required = false) String internalToken,
            @RequestBody List<SysMessageInfoVo> messages) {
        String expected = audience == null ? null : audience.getBase64Secret();
        if (expected == null || expected.isEmpty() || !expected.equals(internalToken)) {
            throw UserException.forbidden("无权调用系统消息中心内部写入接口");
        }
        return Result.success(sysMessageInfoService.batchPublish(messages));
    }
}
