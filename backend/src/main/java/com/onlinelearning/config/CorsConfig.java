package com.onlinelearning.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 跨域配置类
 * 允许前端(5175端口)跨域访问后端API
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                // 允许的来源
                .allowedOrigins("http://localhost:5175")
                // 允许的请求方法
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                // 允许的请求头
                .allowedHeaders("*")
                // 暴露Range相关响应头，确保视频播放器能读取
                .exposedHeaders("Content-Range", "Accept-Ranges", "Content-Length")
                // 允许携带认证信息(Cookie、Token等)
                .allowCredentials(true)
                // 预检请求的有效期(秒)
                .maxAge(3600);
    }
}
