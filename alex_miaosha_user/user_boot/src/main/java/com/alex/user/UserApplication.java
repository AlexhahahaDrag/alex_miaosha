package com.alex.user;

import com.ulisesbocchio.jasyptspringboot.annotation.EnableEncryptableProperties;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.micrometer.metrics.autoconfigure.MeterRegistryCustomizer;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

import java.io.File;

@SpringBootApplication
@EnableDiscoveryClient
@ComponentScan(basePackages = {"com.alex.user", "com.alex.common", "com.alex.api.user"})
@EnableEncryptableProperties
// AI Agent：增加 AI 服务 Feign 扫描包，后续 user 模块可直接注入 AiAnalyzeApi 调用 AI 分析
@EnableFeignClients(basePackages = {"com.alex.api.user", "com.alex.api.oss", "com.alex.api.ai"})
public class UserApplication {

    public static void main(String[] args) {
        // 动态判断快照存储路径，兼容 Windows 与 Linux 容器环境，杜绝硬编码 D:\
        String snapshotPath = System.getProperty("JM.SNAPSHOT.PATH");
        if (snapshotPath == null || snapshotPath.isBlank()) {
            File dDrive = new File("D:\\");
            if (dDrive.exists() && dDrive.isDirectory()) {
                System.setProperty("JM.SNAPSHOT.PATH", "D:\\");
            } else {
                System.setProperty("JM.SNAPSHOT.PATH", System.getProperty("java.io.tmpdir", "."));
            }
        }
        SpringApplication.run(UserApplication.class, args);
    }

    @Bean
    MeterRegistryCustomizer<MeterRegistry> configurer(@Value("${spring.application.name}") String applicationName) {
        return (registry -> registry.config().commonTags("application", applicationName));
    }
}
