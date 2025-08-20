package com.example.demo02.service.impl;

import com.entity.system.ChatSession;
import com.example.demo02.dto.ChatMessageDTO;
import com.example.demo02.dto.ChatRequest;
import com.example.demo02.dto.AIResponse;
import com.example.demo02.dto.StreamChatEvent;

import com.example.demo02.service.Assistant;
import com.example.demo02.service.MemoryChatAssistant;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import dev.langchain4j.service.TokenStream;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.ArrayList;

/**
 * AI聊天业务服务实现类
 * 负责处理业务逻辑：会话管理、数据持久化等
 * 委托MemoryChatAssistant处理AI对话（使用@AiService自动记忆功能）
 */
@Service
public class AIServiceImpl implements Assistant {
    
    private static final Logger logger = LoggerFactory.getLogger(AIServiceImpl.class);
    
    private final MemoryChatAssistant memoryChatAssistant; // LangChain4j自动生成的AI助手
    private final ChatSessionService chatSessionService;
    private final ChatMessageService chatMessageService;
    
    /**
     * 构造函数
     */
    public AIServiceImpl(MemoryChatAssistant memoryChatAssistant, 
                         ChatSessionService chatSessionService, 
                         ChatMessageService chatMessageService) {
        this.memoryChatAssistant = memoryChatAssistant;
        this.chatSessionService = chatSessionService;
        this.chatMessageService = chatMessageService;
    }

    /**
     * 流式聊天处理
     * @param request 聊天请求
     * @param userId 用户ID
     * @return 流式聊天事件
     */
    @Override
    public Flux<StreamChatEvent> chatStream(ChatRequest request, Long userId) {
        logger.info("处理用户{}的流式聊天请求", userId);
        
        return Flux.defer(() -> {
            try {
                // 记录开始时间
                AtomicLong startTime = new AtomicLong(System.currentTimeMillis());
                AtomicReference<Long> sessionId = new AtomicReference<>();
                
                return Mono.fromCallable(() -> {
                    // 处理会话逻辑
                    List<ChatMessageDTO> messages = request.getMessages();
                    if (messages.isEmpty()) {
                        throw new IllegalArgumentException("消息列表不能为空");
                    }
                    
                    // 获取或创建会话
                    ChatSession currentSession;
                    if (request.getCreateNewSession() || request.getSessionId() == null) {
                        currentSession = createOrGetSession(request, userId, messages);
                    } else {
                        currentSession = chatSessionService.getSessionByUserAndId(userId, request.getSessionId());
                        if (currentSession == null) {
                            throw new IllegalArgumentException("会话不存在或无权限访问");
                        }
                    }
                    
                    sessionId.set(currentSession.getId());
                    
                    // 保存用户消息到数据库
                    String lastUserMessage = saveUserMessages(currentSession.getId(), messages);
                    if (lastUserMessage == null || lastUserMessage.trim().isEmpty()) {
                        throw new IllegalArgumentException("用户消息内容不能为空");
                    }
                    
                    return lastUserMessage;
                })
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(lastUserMessage -> {
                    return Flux.concat(
                        // 发送开始事件
                        Flux.just(StreamChatEvent.start(sessionId.get())),
                        
                        // 异步处理AI响应
                        Mono.fromCallable(() -> {
                            try {
                                // 直接使用用户消息，不添加角色强化提示（减少token使用）
                                String aiReply = memoryChatAssistant.chat(lastUserMessage, userId);
                                
                                // 计算思考时间
                                int thinkingTime = (int) ((System.currentTimeMillis() - startTime.get()) / 1000);
                                
                                logger.info("AI聊天处理完成，会话ID: {}, 思考时间: {}秒", sessionId.get(), thinkingTime);
                                
                                // 异步保存数据库操作，避免阻塞流式输出
                                Mono.fromRunnable(() -> {
                                    try {
                                        // 保存AI回复到数据库
                                        chatMessageService.saveAssistantMessage(sessionId.get(), aiReply, thinkingTime);
                                        
                                        // 更新会话信息
                                        updateSessionInfo(sessionId.get(), aiReply);
                                        
                                        logger.debug("会话信息更新完成，会话ID: {}", sessionId.get());
                                    } catch (Exception e) {
                                        logger.error("异步数据库操作失败: {}", e.getMessage(), e);
                                    }
                                })
                                .subscribeOn(Schedulers.boundedElastic())
                                .subscribe(); // 异步执行，不阻塞流式输出
                                
                                return new AIResponse(aiReply, sessionId.get(), thinkingTime);
                                
                            } catch (Exception e) {
                                logger.error("AI助手对话失败: {}", e.getMessage(), e);
                                // 保存失败的AI消息
                                try {
                                    chatMessageService.saveFailedMessage(sessionId.get(), "assistant", 
                                        "抱歉，我暂时无法回复您的消息，请稍后再试。", e.getMessage());
                                } catch (Exception saveError) {
                                    logger.error("保存失败消息异常: {}", saveError.getMessage());
                                }
                                throw new RuntimeException("AI助手暂时不可用: " + e.getMessage(), e);
                            }
                        })
                        .subscribeOn(Schedulers.boundedElastic())
                        .flatMapMany(aiResponse -> {
                            // 优化流式输出：按词或短语分块发送消息（提升性能）
                            String message = aiResponse.getMessage();
                            List<StreamChatEvent> events = new ArrayList<>();
                            
                            // 按词分块发送消息（而不是按字符），提升性能
                            String[] words = message.split("(?<=\\s)|(?<=，)|(?<=。)|(?<=！)|(?<=？)|(?<=：)|(?<=；)");
                            StringBuilder currentChunk = new StringBuilder();
                            
                            for (String word : words) {
                                currentChunk.append(word);
                                
                                // 每3-5个词或遇到标点符号发送一次
                                if (currentChunk.length() >= 15 || 
                                    word.matches(".*[。！？：；，]\\s*")) {
                                    events.add(StreamChatEvent.message(currentChunk.toString(), sessionId.get()));
                                    currentChunk = new StringBuilder();
                                }
                            }
                            
                            // 发送剩余内容
                            if (currentChunk.length() > 0) {
                                events.add(StreamChatEvent.message(currentChunk.toString(), sessionId.get()));
                            }
                            
                            // 添加完成事件
                            events.add(StreamChatEvent.complete(aiResponse));
                            
                            return Flux.fromIterable(events)
                                .delayElements(Duration.ofMillis(10)); // 减少延迟到10ms提升响应速度
                        })
                        .onErrorResume(throwable -> {
                            logger.error("AI处理异常: {}", throwable.getMessage(), throwable);
                            return Flux.just(StreamChatEvent.error("AI助手暂时不可用: " + throwable.getMessage(), sessionId.get()));
                        })
                    );
                })
                .onErrorResume(throwable -> {
                    logger.error("流式聊天处理异常: {}", throwable.getMessage(), throwable);
                    return Flux.just(StreamChatEvent.error("聊天服务异常: " + throwable.getMessage(), sessionId.get()));
                });
                
            } catch (Exception e) {
                logger.error("流式聊天初始化异常: {}", e.getMessage(), e);
                return Flux.just(StreamChatEvent.error("聊天服务异常: " + e.getMessage(), null));
            }
        });
    }

    /**
     * 处理完整聊天请求（业务逻辑层）- 保持向后兼容
     * @param request 聊天请求
     * @param userId 用户ID
     * @return AI响应
     * @throws Exception 处理异常
     */
    @Override
    public Flux<AIResponse> chat(ChatRequest request, Long userId) {
        logger.info("处理用户{}的聊天请求", userId);
        
        try {
            // 记录开始时间用于计算思考时间
            long startTime = System.currentTimeMillis();
            
            // 获取消息列表
            List<ChatMessageDTO> messages = request.getMessages();
            
            if (messages.isEmpty()) {
                throw new IllegalArgumentException("消息列表不能为空");
            }
            
            // 处理会话逻辑
            ChatSession currentSession = null;
            Long sessionId = request.getSessionId();
            
            // 如果强制创建新会话或没有会话ID，创建新会话
            if (request.getCreateNewSession() || sessionId == null) {
                currentSession = createOrGetSession(request, userId, messages);
                sessionId = currentSession.getId();
            } else {
                // 验证会话是否属于当前用户
                currentSession = chatSessionService.getSessionByUserAndId(userId, sessionId);
                if (currentSession == null) {
                    throw new IllegalArgumentException("会话不存在或无权限访问");
                }
            }
            
            // 保存用户消息到数据库
            String lastUserMessage = saveUserMessages(sessionId, messages);
            
            if (lastUserMessage == null || lastUserMessage.trim().isEmpty()) {
                throw new IllegalArgumentException("用户消息内容不能为空");
            }
            
            // 调用LangChain4j AI助手进行对话，传入用户ID以支持记忆隔离
            String aiReply;
            try {
                // 直接使用用户消息，不添加角色强化提示（减少token使用）
                aiReply = memoryChatAssistant.chat(lastUserMessage, userId);
            } catch (Exception e) {
                logger.error("AI助手对话失败: {}", e.getMessage(), e);
                // 保存失败的AI消息
                chatMessageService.saveFailedMessage(sessionId, "assistant", 
                    "抱歉，我暂时无法回复您的消息，请稍后再试。", e.getMessage());
                throw new Exception("AI助手暂时不可用: " + e.getMessage(), e);
            }
            
            // 计算思考时间
            int thinkingTime = (int) ((System.currentTimeMillis() - startTime) / 1000);
            
            // 保存AI回复到数据库
            chatMessageService.saveAssistantMessage(sessionId, aiReply, thinkingTime);
            
            // 更新会话信息
            updateSessionInfo(sessionId, aiReply);
            
            logger.info("AI聊天处理完成，会话ID: {}, 思考时间: {}秒", sessionId, thinkingTime);
            
            return Flux.just(new AIResponse(aiReply, sessionId, thinkingTime));
            
        } catch (Exception e) {
            logger.error("AI聊天处理异常: {}", e.getMessage(), e);
            return Flux.error(new Exception("AI聊天服务异常: " + e.getMessage(), e));
        }
    }
    
    /**
     * 创建或获取会话
     */
    @Override
    public ChatSession createOrGetSession(ChatRequest request, Long userId, List<ChatMessageDTO> messages) {
        // 获取第一条用户消息生成标题
        String firstUserMessage = messages.stream()
                .filter(msg -> "user".equals(msg.getRole()))
                .map(ChatMessageDTO::getContent)
                .findFirst()
                .orElse("");
        
        String title = StringUtils.hasText(request.getSessionTitle()) 
                ? request.getSessionTitle() 
                : chatSessionService.generateSessionTitle(firstUserMessage);
        
        return chatSessionService.createSession(userId, title);
    }
    
    /**
     * 保存用户消息到数据库
     */
    @Override
    public String saveUserMessages(Long sessionId, List<ChatMessageDTO> messages) {
        String lastUserMessage = null;
        for (ChatMessageDTO msg : messages) {
            if ("user".equals(msg.getRole())) {
                chatMessageService.saveUserMessage(sessionId, msg.getContent());
                lastUserMessage = msg.getContent();
            }
        }
        return lastUserMessage;
    }
    
    /**
     * 更新会话信息
     */
    @Override
    public void updateSessionInfo(Long sessionId, String response) {
        // 更新会话的最后消息和活跃时间
        chatSessionService.updateLastMessage(sessionId, response);
        chatSessionService.incrementMessageCount(sessionId, 2); // 用户消息+AI回复
        
        logger.debug("会话信息更新完成，会话ID: {}", sessionId);
    }
} 