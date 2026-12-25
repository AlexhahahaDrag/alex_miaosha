package com.alex.oss.config.swagger;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 *description:  swagger配置类
 *author:       alex
 *createDate:   2021/6/6 15:17
 *version:      1.0.0
 */
@Configuration
@Profile({"test", "dev"})
public class SwaggerConfig {

    @Bean
    public GroupedOpenApi ossApi() {
        return GroupedOpenApi.builder()
                .group("alex-oss")
                .packagesToScan("com.alex.oss")
                .pathsToMatch("/**")
                .build();
    }

    @Bean
    public OpenAPI ossOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("alex miaosha oss document")
                        .contact(new Contact().name("alex").url("localhost").email("734663446@qq.com"))
                        .description("ha ha ha ! be happy")
                        .termsOfService("www.baidu.com")
                        .version("1.0-version"));
    }
}
