package com.example.studyroomreservation.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")                    // 对所有接口生效
                .allowedOriginPatterns("*")           // 开发阶段允许所有来源（推荐用 allowedOriginPatterns）
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")
                .allowedHeaders("*")                  // 允许所有请求头
                .allowCredentials(true)               // 如果以后要做登录（携带 cookie / token），必须设为 true
                .maxAge(3600);                        // 预检请求缓存时间（秒）
    }
}