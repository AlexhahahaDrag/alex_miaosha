package com.alex.finance.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 账单提醒配置属性
 */
@Data
@Component
@ConfigurationProperties(prefix = "account-notice")
public class AccountNoticeProperties {

    /**
     * 账单提醒提前天数
     */
    private Integer difDay = 3;
}
