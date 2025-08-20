package com.example.demo03.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.socket.*;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 订单状态变更WebSocket处理器
 */
public class OrderWebSocketHandler implements WebSocketHandler {
    
    private static final Logger log = LoggerFactory.getLogger(OrderWebSocketHandler.class);
    
    // 存储WebSocket会话，key为窗口ID或餐厅ID，value为会话
    private static final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        log.info("订单监听WebSocket连接建立: {}", session.getId());
        
        // 从URI参数中获取窗口ID、餐厅ID或用户ID
        String query = session.getUri().getQuery();
        if (query != null) {
            String[] params = query.split("&");
            for (String param : params) {
                String[] kv = param.split("=");
                if (kv.length == 2) {
                    if ("windowId".equals(kv[0]) || "restaurantId".equals(kv[0]) || "userId".equals(kv[0])) {
                        String key = kv[0] + "_" + kv[1];
                        sessions.put(key, session);
                        log.info("订单监听会话注册成功: {}", key);
                        break;
                    }
                }
            }
        }
        
        // 发送连接成功消息
        sendMessage(session, createMessage("CONNECTION_SUCCESS", "订单监听连接已建立", null));
    }
    
    @Override
    public void handleMessage(WebSocketSession session, WebSocketMessage<?> message) throws Exception {
        log.info("收到订单监听消息: {}", message.getPayload());
        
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
                String windowId = (String) messageData.get("windowId");
                String restaurantId = (String) messageData.get("restaurantId");
                String userId = (String) messageData.get("userId");
                
                if (windowId != null) {
                    sessions.put("windowId_" + windowId, session);
                    log.info("订阅窗口订单变更: {}", windowId);
                }
                if (restaurantId != null) {
                    sessions.put("restaurantId_" + restaurantId, session);
                    log.info("订阅餐厅订单变更: {}", restaurantId);
                }
                if (userId != null) {
                    sessions.put("userId_" + userId, session);
                    log.info("订阅用户订单变更: {}", userId);
                }
                
                sendMessage(session, createMessage("SUBSCRIBE_SUCCESS", "订阅成功", null));
            }
        } catch (Exception e) {
            log.error("处理订单监听消息失败", e);
            sendMessage(session, createMessage("ERROR", "消息处理失败", null));
        }
    }
    
    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        log.error("订单监听WebSocket传输错误: {}", session.getId(), exception);
    }
    
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus closeStatus) throws Exception {
        log.info("订单监听WebSocket连接关闭: {}, 状态: {}", session.getId(), closeStatus);
        
        // 移除会话
        sessions.entrySet().removeIf(entry -> entry.getValue().equals(session));
    }
    
    @Override
    public boolean supportsPartialMessages() {
        return false;
    }
    
    /**
     * 广播订单状态变更消息到指定窗口
     * @param windowId 窗口ID
     * @param orderData 订单数据
     */
    public static void broadcastOrderStatusChange(Long windowId, Map<String, Object> orderData) {
        if (windowId == null) return;
        
        String key = "windowId_" + windowId;
        WebSocketSession session = sessions.get(key);
        
        if (session != null && session.isOpen()) {
            try {
                Map<String, Object> message = createMessage("ORDER_STATUS_CHANGE", "订单状态变更", orderData);
                session.sendMessage(new TextMessage(new ObjectMapper().writeValueAsString(message)));
                log.info("发送订单状态变更消息到窗口: {}", windowId);
            } catch (Exception e) {
                log.error("发送订单状态变更消息失败", e);
                // 移除失效的会话
                sessions.remove(key);
            }
        }
    }
    
    /**
     * 广播订单状态变更消息到指定餐厅
     * @param restaurantId 餐厅ID
     * @param orderData 订单数据
     */
    public static void broadcastOrderStatusChangeToRestaurant(Long restaurantId, Map<String, Object> orderData) {
        if (restaurantId == null) return;
        
        String key = "restaurantId_" + restaurantId;
        WebSocketSession session = sessions.get(key);
        
        if (session != null && session.isOpen()) {
            try {
                Map<String, Object> message = createMessage("ORDER_STATUS_CHANGE", "订单状态变更", orderData);
                session.sendMessage(new TextMessage(new ObjectMapper().writeValueAsString(message)));
                log.info("发送订单状态变更消息到餐厅: {}", restaurantId);
            } catch (Exception e) {
                log.error("发送订单状态变更消息失败", e);
                // 移除失效的会话
                sessions.remove(key);
            }
        }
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
                log.info("发送订单状态变更消息到用户: {}, 订单号: {}", userId, orderData.get("order_no"));
            } catch (Exception e) {
                log.error("发送订单状态变更消息失败", e);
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
        Map<String, Object> messageMap = new ConcurrentHashMap<>();
        messageMap.put("type", type);
        messageMap.put("message", message);
        messageMap.put("timestamp", System.currentTimeMillis());
        if (data != null) {
            messageMap.put("data", data);
        }
        return messageMap;
    }
} 