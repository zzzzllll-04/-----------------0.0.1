package com.sqnu.server.ai.dto;

import java.util.List;

/**
 * AI 对话请求
 */
public class ChatRequest {

    private String message;
    private String conversationId;
    private List<HistoryMsg> history;
    private boolean enableSearch = false;  // 是否启用联网搜索

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getConversationId() { return conversationId; }
    public void setConversationId(String conversationId) { this.conversationId = conversationId; }
    public List<HistoryMsg> getHistory() { return history; }
    public void setHistory(List<HistoryMsg> history) { this.history = history; }
    public boolean isEnableSearch() { return enableSearch; }
    public void setEnableSearch(boolean enableSearch) { this.enableSearch = enableSearch; }

    public static class HistoryMsg {
        private String role;    // "user" | "assistant"
        private String content;
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
    }
}
