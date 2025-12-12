package com.likenotifier.handler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * WebSocket消息处理器
 * 负责管理WebSocket连接和广播点赞消息
 */
@Component
public class LikeNotificationHandler extends TextWebSocketHandler {

    private static final Logger logger = LoggerFactory.getLogger(LikeNotificationHandler.class);

    // 存储所有活跃的WebSocket会话
    private final CopyOnWriteArrayList<WebSocketSession> sessions = new CopyOnWriteArrayList<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        sessions.add(session);
        logger.info("新的WebSocket连接建立: {}, 当前连接数: {}", session.getId(), sessions.size());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        sessions.remove(session);
        logger.info("WebSocket连接关闭: {}, 当前连接数: {}", session.getId(), sessions.size());
    }

    /**
     * 广播点赞消息到所有连接的客户端
     */
    public void broadcastLikeMessage(String message) {
        logger.info("广播点赞消息: {}", message);

        for (WebSocketSession session : sessions) {
            if (session.isOpen()) {
                try {
                    session.sendMessage(new TextMessage(message));
                } catch (IOException e) {
                    logger.error("发送消息失败: {}", e.getMessage());
                }
            }
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        // 处理来自客户端的消息（如果需要）
        logger.debug("收到客户端消息: {}", message.getPayload());
    }
}
