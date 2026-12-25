package com.alex.ai.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * AI Swagger / OpenAPI 配置（Knife4j + Apifox 导入用）。
 */
@Configuration
@Profile({"test", "dev", "prod"})
public class SwaggerConfig {

    @Bean
    public GroupedOpenApi aiApi() {
        return GroupedOpenApi.builder()
                .group("alex-ai")
                .packagesToScan("com.alex.ai")
                .pathsToMatch("/**")
                .build();
    }

    @Bean
    public OpenAPI aiOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("alex miaosha ai document")
                        .contact(new Contact().name("alex").url("localhost").email("734663446@qq.com"))
                        .description("AI chat / stream APIs for Apifox and Knife4j")
                        .termsOfService("www.baidu.com")
                        .version("1.0-version"));
    }
}
