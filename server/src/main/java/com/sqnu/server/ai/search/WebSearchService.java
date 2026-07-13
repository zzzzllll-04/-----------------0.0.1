package com.sqnu.server.ai.search;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 联网搜索服务 — 当数据库/本地知识库无法回答时，联网获取信息
 * <p>支持 Bing Search API，无Key时使用 DuckDuckGo 回退</p>
 */
@Service
public class WebSearchService {

    private static final Logger log = LoggerFactory.getLogger(WebSearchService.class);

    @Value("${ai.search.bing-key:}")
    private String bingApiKey;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public WebSearchService(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * 执行联网搜索，返回格式化的搜索结果文本（最多5秒超时）
     */
    public String search(String query) {
        try {
            // 用 CompletableFuture 实现超时控制
            java.util.concurrent.CompletableFuture<List<SearchResult>> future =
                    java.util.concurrent.CompletableFuture.supplyAsync(() -> {
                        if (bingApiKey != null && !bingApiKey.isBlank()) {
                            return searchBing(query);
                        } else {
                            return searchDuckDuckGo(query);
                        }
                    });

            List<SearchResult> results = future.get(5, java.util.concurrent.TimeUnit.SECONDS);

            if (results.isEmpty()) {
                return "";
            }
            return formatResults(results);
        } catch (java.util.concurrent.TimeoutException e) {
            log.warn("搜索超时(5s)，跳过联网搜索");
            return "";
        } catch (Exception e) {
            log.warn("搜索异常: {}", e.getMessage());
            return "";
        }
    }

    /**
     * Bing Web Search API
     */
    private List<SearchResult> searchBing(String query) {
        try {
            String url = "https://api.bing.microsoft.com/v7.0/search?q=" +
                    java.net.URLEncoder.encode(query, "UTF-8") + "&count=5&mkt=zh-CN";

            HttpHeaders headers = new HttpHeaders();
            headers.set("Ocp-Apim-Subscription-Key", bingApiKey);
            HttpEntity<Void> entity = new HttpEntity<>(headers);

            ResponseEntity<String> resp = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            JsonNode root = objectMapper.readTree(resp.getBody());
            List<SearchResult> results = new ArrayList<>();

            JsonNode webPages = root.path("webPages").path("value");
            if (webPages.isArray()) {
                for (JsonNode page : webPages) {
                    results.add(new SearchResult(
                            page.path("name").asText(),
                            page.path("snippet").asText(),
                            page.path("url").asText()
                    ));
                }
            }
            log.info("Bing搜索成功: query={}, 结果数={}", query, results.size());
            return results;
        } catch (Exception e) {
            log.warn("Bing搜索失败: {}, 降级为DuckDuckGo", e.getMessage());
            return searchDuckDuckGo(query);
        }
    }

    /**
     * DuckDuckGo Instant Answer API（免费，无需Key）
     */
    private List<SearchResult> searchDuckDuckGo(String query) {
        try {
            String url = "https://api.duckduckgo.com/?q=" +
                    java.net.URLEncoder.encode(query, "UTF-8") + "&format=json&no_html=1&skip_disambig=1";

            ResponseEntity<String> resp = restTemplate.getForEntity(url, String.class);
            JsonNode root = objectMapper.readTree(resp.getBody());
            List<SearchResult> results = new ArrayList<>();

            // Abstract
            String abstractText = root.path("AbstractText").asText();
            String abstractUrl = root.path("AbstractURL").asText();
            if (!abstractText.isBlank()) {
                results.add(new SearchResult(
                        root.path("Heading").asText(""),
                        abstractText,
                        abstractUrl
                ));
            }

            // Related topics
            JsonNode related = root.path("RelatedTopics");
            if (related.isArray()) {
                for (JsonNode topic : related) {
                    String text = topic.path("Text").asText();
                    String firstUrl = topic.path("FirstURL").asText();
                    if (!text.isBlank() && !firstUrl.isBlank()) {
                        results.add(new SearchResult("", text, firstUrl));
                    }
                }
            }

            if (!results.isEmpty()) {
                log.info("DuckDuckGo搜索成功: query={}, 结果数={}", query, results.size());
            }
            return results;
        } catch (Exception e) {
            log.warn("DuckDuckGo搜索失败: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    private String formatResults(List<SearchResult> results) {
        return results.stream()
                .limit(5)
                .map(r -> {
                    String title = r.title != null && !r.title.isEmpty() ? "**" + r.title + "**\n" : "";
                    return title + r.snippet + "\n来源: " + r.url;
                })
                .collect(Collectors.joining("\n\n---\n\n"));
    }

    private static class SearchResult {
        final String title;
        final String snippet;
        final String url;

        SearchResult(String title, String snippet, String url) {
            this.title = title;
            this.snippet = snippet;
            this.url = url;
        }
    }
}
