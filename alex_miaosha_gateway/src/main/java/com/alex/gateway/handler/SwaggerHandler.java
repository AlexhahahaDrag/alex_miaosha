package com.alex.gateway.handler;

import com.alex.gateway.config.SwaggerResourceConfig;
import com.alex.gateway.config.SwaggerResourceConfig.SwaggerResource;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * description:
 * author:       majf
 * createDate:   2022/10/8 17:05
 * version:      1.0.0
 */
@RestController
@RequestMapping(value = "/swagger-resources")
@RequiredArgsConstructor
public class SwaggerHandler {

    private final SwaggerResourceConfig swaggerResources;

    /**
     * Swagger安全配置
     */
    @GetMapping("/configuration/security")
    public Mono<ResponseEntity<Map<String, Object>>> securityConfiguration() {
        return Mono.just(new ResponseEntity<>(Collections.emptyMap(), HttpStatus.OK));
    }

    /**
     * Swagger UI配置
     */
    @GetMapping("/configuration/ui")
    public Mono<ResponseEntity<Map<String, Object>>> uiConfiguration() {
        return Mono.just(new ResponseEntity<>(Collections.emptyMap(), HttpStatus.OK));
    }

    /**
     * Swagger资源配置，微服务中各个服务的api-docs信息
     */
    @GetMapping()
    public Mono<ResponseEntity<List<SwaggerResource>>> swaggerResources() {
        return Mono.just(new ResponseEntity<>(swaggerResources.get(), HttpStatus.OK));
    }
}
