package com.example.demo02.controller.ChatController;


import com.entity.system.ChatMessage;
import com.entity.system.ChatSession;
import com.example.demo02.dto.AIResponse;
import com.example.demo02.dto.ChatRequest;
import com.example.demo02.dto.ChatSessionRequest;
import com.example.demo02.dto.ChatSessionResponse;
import com.example.demo02.service.Assistant;
import com.example.demo02.utils.UserAuthUtil;
import com.exception.StudentException;
import com.result.Result;

import com.example.demo02.service.impl.AIServiceImpl;
import com.example.demo02.service.impl.ChatMessageService;
import com.example.demo02.service.impl.ChatSessionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.stream.Collectors;

import com.example.demo02.dto.StreamChatEvent;

@RestController
@RequestMapping("/ai")
public class ChatController {

    private static final Logger logger = LoggerFactory.getLogger(ChatController.class);
    
    private final Assistant aiService; // AI业务服务
    private final ChatSessionService chatSessionService;
    private final ChatMessageService chatMessageService;

    /**
     * 构造函数
     * @param aiService AI业务服务，处理聊天逻辑和会话记忆
     * @param chatSessionService 聊天会话服务
     * @param chatMessageService 聊天消息服务
     */
    public ChatController(AIServiceImpl aiService, ChatSessionService chatSessionService, ChatMessageService chatMessageService) {
        this.aiService = aiService;
        this.chatSessionService = chatSessionService;
        this.chatMessageService = chatMessageService;
    }

    /**
     * 流式聊天接口（SSE流式输出）
     */
    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<StreamChatEvent>> chatStream(@Valid @RequestBody ChatRequest request) {
        try {
            // 从JWT Token中获取当前登录用户ID
            Long userId = UserAuthUtil.getCurrentUserId();
            logger.info("用户{}发起流式AI对话请求", userId);
            
            // 调用AI业务服务处理流式聊天请求
            return aiService.chatStream(request, userId)
                    .map(event -> ServerSentEvent.<StreamChatEvent>builder()
                            .data(event)
                            .event(event.getType())
                            .id(String.valueOf(event.getTimestamp()))
                            .build())
                    .onErrorResume(throwable -> {
                        logger.error("流式聊天处理异常: {}", throwable.getMessage(), throwable);
                        StreamChatEvent errorEvent = StreamChatEvent.error(
                            "聊天服务异常: " + throwable.getMessage(), 
                            null
                        );
                        return Flux.just(ServerSentEvent.<StreamChatEvent>builder()
                                .data(errorEvent)
                                .event("error")
                                .build());
                    });
            
        } catch (StudentException e) {
            logger.warn("用户认证失败: {}", e.getMessage());
            StreamChatEvent errorEvent = StreamChatEvent.error("请先登录", null);
            return Flux.just(ServerSentEvent.<StreamChatEvent>builder()
                    .data(errorEvent)
                    .event("error")
                    .build());
        } catch (Exception e) {
            logger.error("流式聊天服务异常: {}", e.getMessage(), e);
            StreamChatEvent errorEvent = StreamChatEvent.error("聊天服务异常: " + e.getMessage(), null);
            return Flux.just(ServerSentEvent.<StreamChatEvent>builder()
                    .data(errorEvent)
                    .event("error")
                    .build());
        }
    }

    /**
     * 完整的聊天接口（POST方法，支持消息历史和会话管理）- 保持向后兼容
     */
    @PostMapping("/chat")
    public Result<?> chat(@Valid @RequestBody ChatRequest request) {
        try {
            // 从JWT Token中获取当前登录用户ID
            Long userId = UserAuthUtil.getCurrentUserId();
            logger.info("用户{}发起AI对话请求", userId);
            
            // 调用AI业务服务处理聊天请求
            return aiService.chat(request, userId)
                    .map(response -> Result.success(
                        new ChatResponse(response.getMessage(), response.getSessionId(), response.getThinkingTime()), 
                        "AI对话成功"
                    ))
                    .onErrorResume(throwable -> {
                        logger.error("聊天处理异常: {}", throwable.getMessage(), throwable);
                        return Mono.just(Result.error(null, "聊天服务异常: " + throwable.getMessage()));
                    })
                    .blockFirst(); // 阻塞获取第一个结果以保持向后兼容
            
        } catch (StudentException e) {
            logger.warn("用户认证失败: {}", e.getMessage());
            return Result.error(null, "请先登录");
        } catch (IllegalArgumentException e) {
            logger.warn("请求参数错误: {}", e.getMessage());
            return Result.error(null, e.getMessage());
        } catch (Exception e) {
            logger.error("AI聊天服务异常: {}", e.getMessage(), e);
            return Result.error(null, "AI聊天服务异常: " + e.getMessage());
        }
    }

    
    /**
     * 获取用户的会话列表
     */
    @GetMapping("/sessions")
    public Result<List<ChatSessionResponse>> getUserSessions() {
        try {
            // 从JWT Token中获取当前登录用户ID
            Long userId = UserAuthUtil.getCurrentUserId();
            logger.info("用户{}请求获取AI会话列表", userId);
            
            List<ChatSession> sessions = chatSessionService.getUserActiveSessions(userId);
            List<ChatSessionResponse> responses = sessions.stream()
                    .map(this::convertToResponse)
                    .collect(Collectors.toList());
            
            return Result.success(responses, "获取会话列表成功");
        } catch (StudentException e) {
            logger.warn("用户认证失败: {}", e.getMessage());
            return Result.error(null, "请先登录");
        } catch (Exception e) {
            logger.error("获取会话列表失败: {}", e.getMessage(), e);
            return Result.error(null, "获取会话列表失败");
        }
    }
    
    /**
     * 获取指定会话的详细信息和消息历史
     */
    @GetMapping("/sessions/{sessionId}")
    public Result<ChatSessionResponse> getSessionDetail(@PathVariable("sessionId") Long sessionId) {
        try {
            // 从JWT Token中获取当前登录用户ID
            Long userId = UserAuthUtil.getCurrentUserId();
            logger.info("用户{}请求获取会话{}详情", userId, sessionId);
            
            ChatSession session = chatSessionService.getSessionByUserAndId(userId, sessionId);
            if (session == null) {
                return Result.error(null, "会话不存在或无权限访问");
            }
            
            ChatSessionResponse response = convertToResponse(session);
            
            // 获取消息历史
            List<ChatMessage> messages = chatMessageService.getSessionMessages(sessionId);
            List<ChatSessionResponse.ChatMessageResponse> messageResponses = messages.stream()
                    .map(this::convertMessageToResponse)
                    .collect(Collectors.toList());
            
            response.setMessages(messageResponses);
            
            return Result.success(response, "获取会话详情成功");
        } catch (StudentException e) {
            logger.warn("用户认证失败: {}", e.getMessage());
            return Result.error(null, "请先登录");
        } catch (Exception e) {
            logger.error("获取会话详情失败: {}", e.getMessage(), e);
            return Result.error(null, "获取会话详情失败");
        }
    }
    
    /**
     * 会话管理接口（创建、更新、删除、归档）
     */
    @PostMapping("/sessions")
    public Result<?> manageSession(@Valid @RequestBody ChatSessionRequest request) {
        try {
            // 从JWT Token中获取当前登录用户ID
            Long userId = UserAuthUtil.getCurrentUserId();
            logger.info("用户{}执行会话管理操作: {}", userId, request.getAction());
            
            switch (request.getAction()) {
                case "create":
                    ChatSession newSession = chatSessionService.createSession(userId, request.getTitle());
                    return Result.success(convertToResponse(newSession), "创建会话成功");
                    
                case "update":
                    if (request.getSessionId() == null) {
                        return Result.error(null, "更新操作需要提供会话ID");
                    }
                    boolean updated = chatSessionService.updateSessionTitle(userId, request.getSessionId(), request.getTitle());
                    return updated ? Result.success(null, "更新成功") : Result.error(null, "更新失败");
                    
                case "delete":
                    if (request.getSessionId() == null) {
                        return Result.error(null, "删除操作需要提供会话ID");
                    }
                    boolean deleted = chatSessionService.deleteSession(userId, request.getSessionId());
                    return deleted ? Result.success(null, "删除成功") : Result.error(null, "删除失败");
                    
                case "archive":
                    if (request.getSessionId() == null) {
                        return Result.error(null, "归档操作需要提供会话ID");
                    }
                    boolean archived = chatSessionService.archiveSession(userId, request.getSessionId());
                    return archived ? Result.success(null, "归档成功") : Result.error(null, "归档失败");
                    
                default:
                    return Result.error(null, "不支持的操作类型");
            }
        } catch (StudentException e) {
            logger.warn("用户认证失败: {}", e.getMessage());
            return Result.error(null, "请先登录");
        } catch (Exception e) {
            logger.error("会话管理操作失败: {}", e.getMessage(), e);
            return Result.error(null, "操作失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除指定会话
     */
    @DeleteMapping("/sessions/{sessionId}")
    public Result<String> deleteSession(@PathVariable("sessionId") Long sessionId) {
        try {
            // 从JWT Token中获取当前登录用户ID
            Long userId = UserAuthUtil.getCurrentUserId();
            logger.info("用户{}删除会话{}", userId, sessionId);
            
            boolean deleted = chatSessionService.deleteSession(userId, sessionId);
            return deleted ? Result.success(null, "删除成功") : Result.error(null, "删除失败");
        } catch (StudentException e) {
            logger.warn("用户认证失败: {}", e.getMessage());
            return Result.error(null, "请先登录");
        } catch (Exception e) {
            logger.error("删除会话失败: {}", e.getMessage(), e);
            return Result.error(null, "删除失败: " + e.getMessage());
        }
    }
    
    /**
     * 转换ChatSession到ChatSessionResponse
     */
    private ChatSessionResponse convertToResponse(ChatSession session) {
        ChatSessionResponse response = new ChatSessionResponse();
        response.setId(session.getId());
        response.setTitle(session.getTitle());
        response.setSummary(session.getSummary());
        response.setLastMessage(session.getLastMessage());
        response.setLastActiveTime(session.getLastActiveTime());
        response.setCreatedAt(session.getCreatedAt());
        response.setStatus(session.getStatus());
        response.setMessageCount(session.getMessageCount());
        return response;
    }
    
    /**
     * 转换ChatMessage到ChatMessageResponse
     */
    private ChatSessionResponse.ChatMessageResponse convertMessageToResponse(ChatMessage message) {
        ChatSessionResponse.ChatMessageResponse response = new ChatSessionResponse.ChatMessageResponse();
        response.setId(message.getId());
        response.setRole(message.getRole());
        response.setContent(message.getContent());
        response.setMessageType(message.getMessageType());
        response.setStatus(message.getStatus());
        response.setThinkingTime(message.getThinkingTime());
        response.setSequence(message.getSequence());
        response.setCreatedAt(message.getCreatedAt());
        response.setErrorMessage(message.getErrorMessage());
        return response;
    }
    
    /**
     * 聊天响应类
     */
    public static class ChatResponse {
        private String message;
        private Long sessionId;
        private Integer thinkingTime;
        
        public ChatResponse(String message, Long sessionId, Integer thinkingTime) {
            this.message = message;
            this.sessionId = sessionId;
            this.thinkingTime = thinkingTime;
        }
        
        // Getters
        public String getMessage() { return message; }
        public Long getSessionId() { return sessionId; }
        public Integer getThinkingTime() { return thinkingTime; }
    }
}