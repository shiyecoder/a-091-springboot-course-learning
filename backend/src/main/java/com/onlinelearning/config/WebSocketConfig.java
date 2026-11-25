package com.onlinelearning.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.server.standard.ServerEndpointExporter;

/**
 * WebSocket配置类
 * 启用WebSocket支持，用于弹幕实时通信
 */
@Configuration
public class WebSocketConfig {

    /**
     * 注册WebSocket端点导出器
     * 使@ServerEndpoint注解的类生效
     */
    @Bean
    public ServerEndpointExporter serverEndpointExporter() {
        return new ServerEndpointExporter();
    }
}
