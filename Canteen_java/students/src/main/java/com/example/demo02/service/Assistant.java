package com.example.demo02.service;

import com.entity.system.ChatSession;
import com.example.demo02.dto.AIResponse;
import com.example.demo02.dto.ChatMessageDTO;
import com.example.demo02.dto.ChatRequest;
import com.example.demo02.dto.StreamChatEvent;
import reactor.core.publisher.Flux;

import java.util.List;


public interface Assistant {

  /**
   * 流式聊天接口
   * @param request 聊天请求
   * @param userId 用户ID
   * @return 流式聊天事件
   */
  Flux<StreamChatEvent> chatStream(ChatRequest request, Long userId);

  /**
   * 传统聊天接口（保持向后兼容）
   * @param request 聊天请求
   * @param userId 用户ID
   * @return AI响应Flux
   */
  Flux<AIResponse> chat(ChatRequest request, Long userId);

  ChatSession createOrGetSession(ChatRequest request, Long userId, List<ChatMessageDTO> messages);

  String saveUserMessages(Long sessionId, List<ChatMessageDTO> messages);

   void updateSessionInfo(Long sessionId, String response);
}