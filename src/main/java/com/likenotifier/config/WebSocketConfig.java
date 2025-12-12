package com.likenotifier.config;

import com.likenotifier.handler.LikeNotificationHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * WebSocket配置
 */
@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final LikeNotificationHandler likeNotificationHandler;

    public WebSocketConfig(LikeNotificationHandler likeNotificationHandler) {
        this.likeNotificationHandler = likeNotificationHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(likeNotificationHandler, "/ws/likes")
                .setAllowedOrigins("*"); // 允许所有来源（生产环境建议限制）
    }
}
