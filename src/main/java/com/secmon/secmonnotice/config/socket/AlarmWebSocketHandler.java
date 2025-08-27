package com.secmon.secmonnotice.config.socket;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class AlarmWebSocketHandler extends TextWebSocketHandler {

    private static final Map<String, WebSocketSession> userSessions = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    // 新增：连接建立时触发，打印连接信息（关键！验证是否被当前处理器处理）
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        super.afterConnectionEstablished(session);
        // 打印连接的唯一ID和路径
        System.out.println("=== 新的WebSocket连接建立 ===");
        System.out.println("连接ID：" + session.getId());
        System.out.println("连接路径：" + session.getUri()); // 必须包含/ws，否则路径错误
        System.out.println("客户端IP：" + session.getRemoteAddress());
        System.out.println("==========================");
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        try {
            String payload = message.getPayload();
            System.out.println("收到WebSocket消息：");
            System.out.println("消息长度：" + payload.length());
            System.out.println("消息内容：[" + payload + "]");
            System.out.println("消息是否为'undefined'：" + "undefined".equals(payload));

            if (payload == null || payload.trim().isEmpty() || "undefined".equals(payload.trim())) {
                System.err.println("拒绝处理非法消息：" + payload);
                return;
            }

            Map<String, Object> data = objectMapper.readValue(payload, Map.class);
            if ("init".equals(data.get("type")) && data.get("openid") != null) {
                String openid = data.get("openid").toString();
                userSessions.put(openid, session);
                System.out.println("用户 " + openid + " 建立WebSocket连接");
            }
        } catch (Exception e) {
            System.err.println("处理WebSocket消息出错: " + e.getMessage());
            e.printStackTrace(); // 打印完整堆栈，方便定位解析错误
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        userSessions.entrySet().removeIf(entry -> entry.getValue().equals(session));
        System.out.println("WebSocket连接已关闭：" + session.getId());
    }

    public static boolean sendAlarmMessage(String openid, String content) {
        WebSocketSession session = userSessions.get(openid);
        if (session != null && session.isOpen()) {
            try {
                String message = String.format("{\"type\":\"alarm\",\"content\":\"%s\"}", content);
                session.sendMessage(new TextMessage(message));
                return true;
            } catch (IOException e) {
                System.err.println("发送WebSocket消息失败: " + e.getMessage());
            }
        }
        return false;
    }
}
