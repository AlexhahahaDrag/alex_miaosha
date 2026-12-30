package com.alex.api.user.message.config;

import com.alex.common.config.FeignConfig;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.beans.factory.annotation.Value;

/**
 * 内部消息写入 Feign 鉴权头注入（无登录态的定时任务场景）
 */
public class InternalMessageFeignConfig extends FeignConfig {

    public static final String HEADER_INTERNAL_TOKEN = "X-Internal-Token";

    @Value("${audience.base64Secret:}")
    private String internalToken;

    @Override
    public void apply(RequestTemplate requestTemplate) {
        super.apply(requestTemplate);
        if (internalToken != null && !internalToken.isEmpty()) {
            requestTemplate.header(HEADER_INTERNAL_TOKEN, internalToken);
        }
    }
}
