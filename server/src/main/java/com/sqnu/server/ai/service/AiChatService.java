package com.sqnu.server.ai.service;

import com.sqnu.server.ai.dto.ChatRequest;
import reactor.core.publisher.Flux;

import java.util.Map;

/**
 * AI 对话服务接口 — 基于 Spring AI + DeepSeek
 */
public interface AiChatService {

    /** 流式对话 */
    Flux<String> chatStream(ChatRequest request);

    /** 同步对话 */
    String chat(ChatRequest request);

    /** 获取农业领域知识上下文 */
    Map<String, Object> getContext();
}
