package com.sqnu.server.ai.controller;

import com.sqnu.server.ai.dto.ChatRequest;
import com.sqnu.server.ai.service.AiChatService;
import com.sqnu.server.common.R;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.Map;

/**
 * AI 对话控制器 — 农技助手聊天接口
 */
@RestController
@RequestMapping("/api/v1/ai")
public class AiChatController {

    private final AiChatService aiChatService;

    public AiChatController(AiChatService aiChatService) {
        this.aiChatService = aiChatService;
    }

    /** 流式对话（SSE） */
    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(@RequestBody ChatRequest request) {
        return aiChatService.chatStream(request);
    }

    /** 同步对话 */
    @PostMapping("/chat")
    public R<Map<String, Object>> chat(@RequestBody ChatRequest request) {
        String reply = aiChatService.chat(request);
        Map<String, Object> data = new java.util.LinkedHashMap<>();
        data.put("reply", reply);
        data.put("conversationId", request.getConversationId() != null ? request.getConversationId() : "conv-" + System.currentTimeMillis());
        return R.ok(data);
    }

    /** 获取AI服务状态与上下文 */
    @GetMapping("/status")
    public R<Map<String, Object>> status() {
        return R.ok(aiChatService.getContext());
    }
}
