package com.example.demo02.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.socket.*;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 学生端订单状态变更WebSocket处理器
 */
public class StudentOrderWebSocketHandler implements WebSocketHandler {
    
    private static final Logger log = LoggerFactory.getLogger(StudentOrderWebSocketHandler.class);
    
    // 存储WebSocket会话，key为用户ID，value为会话
    private static final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        log.info("学生端订单监听WebSocket连接建立: {}", session.getId());
        
        // 从URI参数中获取用户ID
        String query = session.getUri().getQuery();
        if (query != null) {
            String[] params = query.split("&");
            for (String param : params) {
                String[] kv = param.split("=");
                if (kv.length == 2 && "userId".equals(kv[0])) {
                    String userId = kv[1];
                    sessions.put("userId_" + userId, session);
                    log.info("学生端订单监听会话注册成功: userId_{}", userId);
                    break;
                }
            }
        }
        
        // 发送连接成功消息
        sendMessage(session, createMessage("CONNECTION_SUCCESS", "学生端订单监听连接已建立", null));
    }
    
    @Override
    public void handleMessage(WebSocketSession session, WebSocketMessage<?> message) throws Exception {
        log.info("收到学生端订单监听消息: {}", message.getPayload());
        
        try {
            // 解析消息
            @SuppressWarnings("unchecked")
            Map<String, Object> messageData = objectMapper.readValue(message.getPayload().toString(), Map.class);
            String type = (String) messageData.get("type");
            
            if ("PING".equals(type)) {
                // 处理心跳消息
                sendMessage(session, createMessage("PONG", "心跳响应", null));
            } else if ("SUBSCRIBE".equals(type)) {
                // 处理订阅消息
                String userId = (String) messageData.get("userId");
                
                if (userId != null) {
                    sessions.put("userId_" + userId, session);
                    log.info("学生订阅订单变更: {}", userId);
                }
                
                sendMessage(session, createMessage("SUBSCRIBE_SUCCESS", "订阅成功", null));
            }
        } catch (Exception e) {
            log.error("处理学生端订单监听消息失败", e);
            sendMessage(session, createMessage("ERROR", "消息处理失败", null));
        }
    }
    
    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        log.error("学生端订单监听WebSocket传输错误: {}", session.getId(), exception);
    }
    
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus closeStatus) throws Exception {
        log.info("学生端订单监听WebSocket连接关闭: {}, 状态: {}", session.getId(), closeStatus);
        
        // 移除会话
        sessions.entrySet().removeIf(entry -> entry.getValue().equals(session));
    }
    
    @Override
    public boolean supportsPartialMessages() {
        return false;
    }
    
    /**
     * 广播订单状态变更消息到指定用户
     * @param userId 用户ID
     * @param orderData 订单数据
     */
    public static void broadcastOrderStatusChangeToUser(Long userId, Map<String, Object> orderData) {
        if (userId == null) return;
        
        String key = "userId_" + userId;
        WebSocketSession session = sessions.get(key);
        
        if (session != null && session.isOpen()) {
            try {
                Map<String, Object> message = createMessage("ORDER_STATUS_CHANGE", "订单状态变更", orderData);
                session.sendMessage(new TextMessage(new ObjectMapper().writeValueAsString(message)));
                log.info("发送订单状态变更消息到学生: {}, 订单号: {}", userId, orderData.get("order_no"));
            } catch (Exception e) {
                log.error("发送订单状态变更消息失败", e);
                // 移除失效的会话
                sessions.remove(key);
            }
        } else {
            log.debug("学生用户 {} 的WebSocket会话不存在或已关闭", userId);
        }
    }
    
    /**
     * 广播新订单消息到指定用户（如果需要）
     * @param userId 用户ID
     * @param orderData 订单数据
     */
    public static void broadcastNewOrderToUser(Long userId, Map<String, Object> orderData) {
        if (userId == null) return;
        
        String key = "userId_" + userId;
        WebSocketSession session = sessions.get(key);
        
        if (session != null && session.isOpen()) {
            try {
                Map<String, Object> message = createMessage("NEW_ORDER", "新订单通知", orderData);
                session.sendMessage(new TextMessage(new ObjectMapper().writeValueAsString(message)));
                log.info("发送新订单通知到学生: {}, 订单号: {}", userId, orderData.get("order_no"));
            } catch (Exception e) {
                log.error("发送新订单通知失败", e);
                // 移除失效的会话
                sessions.remove(key);
            }
        }
    }
    
    /**
     * 发送消息到指定会话
     * @param session WebSocket会话
     * @param message 消息内容
     */
    private void sendMessage(WebSocketSession session, Map<String, Object> message) {
        try {
            if (session.isOpen()) {
                String messageStr = objectMapper.writeValueAsString(message);
                session.sendMessage(new TextMessage(messageStr));
            }
        } catch (Exception e) {
            log.error("发送WebSocket消息失败", e);
        }
    }
    
    /**
     * 创建消息对象
     * @param type 消息类型
     * @param message 消息内容
     * @param data 数据
     * @return 消息对象
     */
    private static Map<String, Object> createMessage(String type, String message, Object data) {
        // 创建一个新的ConcurrentHashMap实例，确保线程安全
        Map<String, Object> messageMap = new ConcurrentHashMap<>();
        
        try {
            // 添加null值安全检查，确保所有参数都有默认值
            String safeType = (type != null && !type.trim().isEmpty()) ? type : "UNKNOWN";
            String safeMessage = (message != null && !message.trim().isEmpty()) ? message : "";
            
            // 安全地添加键值对
            messageMap.put("type", safeType);
            messageMap.put("message", safeMessage);
            messageMap.put("timestamp", System.currentTimeMillis());
            
            // 只有在data不为null时才添加data字段
            if (data != null) {
                messageMap.put("data", data);
            }
            
            return messageMap;
            
        } catch (Exception e) {
            log.error("创建WebSocket消息失败", e);
            
            // 创建一个全新的错误消息Map，避免使用可能有问题的messageMap
            Map<String, Object> errorMessage = new ConcurrentHashMap<>();
            try {
                errorMessage.put("type", "ERROR");
                errorMessage.put("message", "消息创建失败");
                errorMessage.put("timestamp", System.currentTimeMillis());
                return errorMessage;
            } catch (Exception ex) {
                // 如果连错误消息都创建失败，返回一个最基本的Map
                log.error("创建错误消息也失败", ex);
                Map<String, Object> basicMessage = new ConcurrentHashMap<>();
                basicMessage.put("type", "ERROR");
                basicMessage.put("message", "系统错误");
                basicMessage.put("timestamp", System.currentTimeMillis());
                return basicMessage;
            }
        }
    }
    
    /**
     * 获取当前连接的会话数量
     */
    public static int getActiveSessionCount() {
        return sessions.size();
    }
    
    /**
     * 检查用户是否在线
     */
    public static boolean isUserOnline(Long userId) {
        if (userId == null) return false;
        String key = "userId_" + userId;
        WebSocketSession session = sessions.get(key);
        return session != null && session.isOpen();
    }
} 