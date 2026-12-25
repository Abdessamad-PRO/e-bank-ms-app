package com.monprojet.ebankservice.feign;

import feign.RequestInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignKeyConfig {

    @Bean
    RequestInterceptor internalKey(@Value("${mcp.key}") String key) {
        return request -> request.header("X-MCP-KEY", key);
    }
}
