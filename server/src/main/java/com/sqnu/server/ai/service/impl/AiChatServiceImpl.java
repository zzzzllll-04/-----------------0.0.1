package com.sqnu.server.ai.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sqnu.server.ai.dto.ChatRequest;
import com.sqnu.server.ai.search.WebSearchService;
import com.sqnu.server.ai.service.AiChatService;
import com.sqnu.server.farmland.repository.TFarmlandRepository;
import com.sqnu.server.iot.repository.TDeviceRepository;
import com.sqnu.server.pest.repository.TPestKnowledgeRepository;
import com.sqnu.server.reference.repository.ReferenceAgriStatRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * AI 对话服务实现 — DeepSeek + 联网搜索增强
 * <p>支持流式SSE，启用联网搜索时自动注入搜索结果上下文</p>
 */
@Service
public class AiChatServiceImpl implements AiChatService {

    private static final Logger log = LoggerFactory.getLogger(AiChatServiceImpl.class);

    @Value("${ai.qwen.api-key:}")
    private String apiKey;

    @Value("${ai.qwen.base-url:https://api.deepseek.com/v1}")
    private String baseUrl;

    @Value("${ai.qwen.model:deepseek-chat}")
    private String model;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final TFarmlandRepository farmlandRepo;
    private final TDeviceRepository deviceRepo;
    private final TPestKnowledgeRepository pestKnowledgeRepo;
    private final ReferenceAgriStatRepository agriStatRepo;
    private final WebSearchService webSearchService;

    public AiChatServiceImpl(RestTemplate restTemplate, ObjectMapper objectMapper,
                              TFarmlandRepository farmlandRepo, TDeviceRepository deviceRepo,
                              TPestKnowledgeRepository pestKnowledgeRepo,
                              ReferenceAgriStatRepository agriStatRepo,
                              WebSearchService webSearchService) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
        this.farmlandRepo = farmlandRepo;
        this.deviceRepo = deviceRepo;
        this.pestKnowledgeRepo = pestKnowledgeRepo;
        this.agriStatRepo = agriStatRepo;
        this.webSearchService = webSearchService;
    }

    private String buildSystemPrompt() {
        LocalDateTime now = LocalDateTime.now();
        String currentDate = now.format(DateTimeFormatter.ofPattern("yyyy年MM月dd日"));
        String currentTime = now.format(DateTimeFormatter.ofPattern("HH:mm"));
        String season = getSeason(now.getMonthValue());
        String solarTerm = getSolarTerm(now);

        return """
            你是"商丘市智能农田管理系统"的AI农技助手，专门为商丘市的农户、农技人员和管理者提供农业技术服务。

            【当前时间】
            今天是 {DATE} {WEEKDAY}，当前时间 {TIME}，季节: {SEASON}，节气: {SOLARTERM}。
            在回答任何涉及时效性的问题（如：当前应该种什么、什么时候收、现在什么天气）时，
            必须基于以上当前日期回答，不要使用过时信息。

            你的知识领域：
            - 商丘市农业概况：耕地1025万亩，粮食年产超140亿斤，2区6县1市
            - 主要作物：小麦（906万亩）、玉米（659万亩）、花生、棉花、蔬菜
            - 高标准农田：累计建成约787万亩
            - 土壤类型：以潮土为主（85%以上），另有砂姜黑土、褐土
            - 气候：暖温带半湿润大陆性季风气候，年均温14.3°C，年降水708mm
            - 物联网设备：土壤墒情、气象站、虫情测报、智能灌溉、水肥一体等

            请用中文回答，回答要专业、简洁、实用。如果不确定，请如实说明。用Markdown格式回复。
            """
                .replace("{DATE}", currentDate)
                .replace("{WEEKDAY}", getDayOfWeek(now))
                .replace("{TIME}", currentTime)
                .replace("{SEASON}", season)
                .replace("{SOLARTERM}", solarTerm);
    }

    private String getSeason(int month) {
        if (month >= 3 && month <= 5) return "春季（小麦拔节-抽穗，玉米备耕）";
        if (month >= 6 && month <= 8) return "夏季（小麦收获-玉米播种-管理关键期）";
        if (month >= 9 && month <= 11) return "秋季（玉米收获-冬小麦播种）";
        return "冬季（冬小麦越冬期）";
    }

    private String getDayOfWeek(LocalDateTime dt) {
        return switch (dt.getDayOfWeek()) {
            case MONDAY -> "周一"; case TUESDAY -> "周二";
            case WEDNESDAY -> "周三"; case THURSDAY -> "周四";
            case FRIDAY -> "周五"; case SATURDAY -> "周六"; case SUNDAY -> "周日";
        };
    }

    private String getSolarTerm(LocalDateTime dt) {
        int m = dt.getMonthValue();
        int d = dt.getDayOfMonth();
        // 简化的节气判断（基于大致日期范围）
        if ((m == 3 && d >= 20) || (m == 4 && d <= 4)) return "春分/清明";
        if ((m == 4 && d >= 19) || (m == 5 && d <= 5)) return "谷雨/立夏";
        if ((m == 5 && d >= 20) || (m == 6 && d <= 5)) return "小满/芒种";
        if ((m == 6 && d >= 21) || (m == 7 && d <= 6)) return "夏至/小暑";
        if ((m == 7 && d >= 22) || (m == 8 && d <= 7)) return "大暑/立秋";
        if ((m == 8 && d >= 22) || (m == 9 && d <= 7)) return "处暑/白露";
        if ((m == 9 && d >= 22) || (m == 10 && d <= 8)) return "秋分/寒露";
        if ((m == 10 && d >= 23) || (m == 11 && d <= 7)) return "霜降/立冬";
        if ((m == 11 && d >= 22) || (m == 12 && d <= 7)) return "小雪/大雪";
        if ((m == 12 && d >= 21) || (m == 1 && d <= 5)) return "冬至/小寒";
        if ((m == 1 && d >= 20) || (m == 2 && d <= 3)) return "大寒/立春";
        if ((m == 2 && d >= 18) || (m == 3 && d <= 5)) return "雨水/惊蛰";
        return "";
    }

    private boolean isValidKey() {
        return apiKey != null && !apiKey.isBlank()
                && !apiKey.startsWith("sk-placeholder")
                && apiKey.length() >= 16;
    }

    @Override
    public Flux<String> chatStream(ChatRequest request) {
        if (!isValidKey()) {
            return Flux.just(fallbackOrSearch(request));
        }

        Sinks.Many<String> sink = Sinks.many().unicast().onBackpressureBuffer();

        Thread.startVirtualThread(() -> {
            try {
                // 🔍 联网搜索：启用时先搜索再注入上下文
                String searchContext = "";
                if (request.isEnableSearch() && request.getMessage() != null) {
                    sink.tryEmitNext("🔍 正在联网搜索: " + request.getMessage() + "\n\n");
                    searchContext = webSearchService.search(request.getMessage());
                    if (!searchContext.isEmpty()) {
                        log.info("联网搜索结果已注入: {} chars", searchContext.length());
                    }
                }

                // 构建消息列表
                List<Map<String, String>> messages = new ArrayList<>();
                String systemPrompt = buildSystemPrompt();
                if (!searchContext.isEmpty()) {
                    systemPrompt += "\n\n【联网搜索结果】\n" + searchContext
                            + "\n\n请基于以上搜索结果，结合你的农业知识，为用户提供准确、专业的回答。必须标注信息来源。";
                }
                messages.add(Map.of("role", "system", "content", systemPrompt));

                if (request.getHistory() != null) {
                    for (ChatRequest.HistoryMsg msg : request.getHistory()) {
                        messages.add(Map.of("role", msg.getRole(), "content",
                                msg.getContent() != null ? msg.getContent() : ""));
                    }
                }
                messages.add(Map.of("role", "user", "content",
                        request.getMessage() != null ? request.getMessage() : ""));

                // 构建请求体
                Map<String, Object> body = new LinkedHashMap<>();
                body.put("model", model);
                body.put("messages", messages);
                body.put("stream", true);
                body.put("temperature", 0.7);
                body.put("max_tokens", 2048);

                byte[] bodyBytes = objectMapper.writeValueAsBytes(body);

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                // 尝试多种认证格式
                headers.set("Authorization", "Bearer " + apiKey);
                headers.set("api-key", apiKey);

                String url = baseUrl + "/chat/completions";
                log.info("调用 AI API: model={}, url={}", model, url);

                restTemplate.execute(url, HttpMethod.POST,
                        requestCallback -> {
                            requestCallback.getHeaders().addAll(headers);
                            requestCallback.getBody().write(bodyBytes);
                        },
                        responseExtractor -> {
                            try (var reader = new java.io.BufferedReader(
                                    new java.io.InputStreamReader(responseExtractor.getBody()))) {
                                String line;
                                while ((line = reader.readLine()) != null) {
                                    if (line.startsWith("data: ")) {
                                        String data = line.substring(6).trim();
                                        if ("[DONE]".equals(data)) break;
                                        try {
                                            JsonNode node = objectMapper.readTree(data);
                                            JsonNode choices = node.path("choices");
                                            if (choices.isArray() && choices.size() > 0) {
                                                JsonNode delta = choices.get(0).path("delta");
                                                String content = delta.path("content").asText();
                                                if (!content.isEmpty()) {
                                                    sink.tryEmitNext(content);
                                                }
                                            }
                                        } catch (Exception e) {
                                            log.debug("SSE解析跳过: {}", data);
                                        }
                                    }
                                }
                            }
                            return null;
                        });

                sink.tryEmitComplete();

            } catch (Exception e) {
                String errMsg = e.getMessage();
                // 尝试从异常中提取响应体
                if (errMsg != null && errMsg.contains("\"error\"")) {
                    log.error("AI API错误详情: {}", errMsg);
                } else {
                    log.error("AI API调用失败: {}", errMsg);
                }
                sink.tryEmitNext("\n\n> ⚠️ API调用异常: " + errMsg + "\n\n");
                sink.tryEmitNext(fallbackAnswer(request.getMessage()));
                sink.tryEmitComplete();
            }
        });

        return sink.asFlux();
    }

    @Override
    public String chat(ChatRequest request) {
        return chatStream(request)
                .collectList()
                .map(list -> String.join("", list))
                .block();
    }

    @Override
    public Map<String, Object> getContext() {
        Map<String, Object> ctx = new LinkedHashMap<>();
        ctx.put("farmlandCount", farmlandRepo.count());
        ctx.put("deviceCount", deviceRepo.count());
        ctx.put("onlineDeviceCount", deviceRepo.findByStatus("ONLINE").size());
        ctx.put("pestKnowledgeCount", pestKnowledgeRepo.count());
        ctx.put("model", isValidKey() ? model + " (DeepSeek)" : "本地知识库(离线模式)");
        ctx.put("apiKeyConfigured", isValidKey());
        ctx.put("currentTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        return ctx;
    }

    // ==================== 本地知识库降级（支持联网搜索） ====================
    private String fallbackOrSearch(ChatRequest request) {
        String question = request.getMessage();
        // 如果启用联网搜索，先搜索
        if (request.isEnableSearch() && question != null && !question.isBlank()) {
            String searchResults = webSearchService.search(question);
            if (!searchResults.isEmpty()) {
                return "🔍 **联网搜索结果**\n\n" + searchResults
                        + "\n\n---\n💡 *当前为离线AI模式，以上为联网搜索原始结果。配置API Key后可获得AI智能总结。*";
            }
        }
        return fallbackAnswer(question);
    }

    private String fallbackAnswer(String question) {
        String q = (question != null ? question : "").toLowerCase().trim();

        if (q.contains("小麦") || q.contains("冬小麦")) {
            return "🌾 **小麦种植要点（商丘地区）**\n\n"
                + "• **播种期**: 10月中旬（日均温16-18°C）\n"
                + "• **主导品种**: 郑麦136、郑麦1860、周麦36号、百农207、西农511\n"
                + "• **播种量**: 10-12.5kg/亩（适期播种）\n"
                + "• **施肥**: 底肥复合肥40-50kg/亩 + 拔节期追施尿素10-15kg/亩\n"
                + "• **灌溉**: 越冬水、拔节水、灌浆水3次关键水\n"
                + "• **病虫害**: 重点防治蚜虫、白粉病、赤霉病\n"
                + "• **收获**: 6月上旬，亩产约450-500kg（全市平均488.5kg/亩）\n\n"
                + "商丘市2024年小麦播种面积906万亩，产量452万吨（占全省1/8）。";
        }
        if (q.contains("玉米") || q.contains("夏玉米")) {
            return "🌽 **玉米种植要点（商丘地区）**\n\n"
                + "• **播种期**: 6月上中旬（小麦收获后抢墒播种）\n"
                + "• **主导品种**: MY73、秋乐368、裕丰303、郑单958、浚单20\n"
                + "• **密度**: 4500-5500株/亩（紧凑型品种宜密）\n"
                + "• **施肥**: 种肥同播复合肥35-40kg/亩 + 大喇叭口期追施尿素20-25kg/亩\n"
                + "• **病虫害**: 重点防治玉米螟、草地贪夜蛾\n"
                + "• **收获**: 9月下旬-10月上旬\n\n"
                + "商丘市2024年玉米播种面积659万亩，产量244万吨。";
        }
        if (q.contains("灌溉") || q.contains("浇水") || q.contains("滴灌") || q.contains("喷灌")) {
            return "💧 **智能灌溉建议**\n\n"
                + "商丘市年均降水708mm，时空分布不均（夏季占50-65%），需补充灌溉。\n\n"
                + "**小麦关键灌溉期**: 越冬水(40-50m³/亩) → 拔节水(35-45m³/亩) → 灌浆水(30-40m³/亩)\n"
                + "**灌溉方式**: 喷灌节水30-40%、滴灌节水50-60%、漫灌传统低效\n\n"
                + "建议根据墒情监测数据精准灌溉。";
        }
        if (q.contains("虫") || q.contains("病害") || q.contains("病虫害") || q.contains("农药")) {
            return "🐛 **商丘市主要病虫害防治**\n\n"
                + "**小麦**: 蚜虫→吡虫啉/啶虫脒(安全间隔14天)、白粉病→三唑酮/戊唑醇(21天)、赤霉病→戊唑醇·咪鲜胺\n"
                + "**玉米**: 玉米螟→辛硫磷/Bt制剂(30天)、草地贪夜蛾→甲维盐/氯虫苯甲酰胺\n"
                + "**绿色防控**: 杀虫灯(每30-50亩1盏)、性诱剂、保护天敌\n\n"
                + "请根据虫情测报数据及时防治，注意农药安全间隔期！";
        }
        if (q.contains("天气") || q.contains("气候") || q.contains("温度") || q.contains("降雨")) {
            return "🌤️ **商丘气候概况**\n\n"
                + "暖温带半湿润大陆性季风气候 | 年均温14.3°C | 年降水708mm | 日照2355h | 无霜期211天\n"
                + "四季: 春温暖多风→夏炎热多雨→秋凉爽日照长→冬寒冷干燥少雪\n"
                + "实时天气数据请在「气候数据」页面查看。";
        }
        if (q.contains("土壤") || q.contains("施肥") || q.contains("肥料")) {
            return "🪴 **商丘土壤与施肥**\n\n"
                + "潮土占85%以上耕地 | 壤质潮土最理想 | 砂质潮土适花生 | 粘质潮土保水保肥\n"
                + "建议每2-3年测土一次，根据检测结果配方施肥。";
        }
        if (q.contains("设备") || q.contains("传感器") || q.contains("物联网")) {
            long online = deviceRepo.findByStatus("ONLINE").size();
            long total = deviceRepo.count();
            return "📡 **物联网设备概况**\n\n系统管理**" + total + "**台设备，**" + online + "**台在线\n"
                + "土壤墒情/气象站/虫情测报/智能泵站/水肥一体/大棚控制/孢子捕捉/水位监测\n"
                + "采用MQTT协议，数据实时上传。";
        }
        if (q.contains("高标准农田") || q.contains("标准农田")) {
            return "⭐ **商丘高标准农田**\n\n累计约787万亩(2019-2024) | 2024新建59.72万亩\n"
                + "三线布局: 东线(虞城/夏邑/永城) | 中线(梁园/睢阳/柘城) | 西线(民权/睢县/宁陵)\n"
                + "标准: 田成方、林成网、路相通、渠相连、旱能浇、涝能排";
        }
        return "🤖 **农技助手**\n\n您好！我可以帮您解答：\n"
            + "🌾作物种植 💧灌溉管理 🐛病虫害防治 🪴土壤施肥\n"
            + "🌤️气象气候 📡物联网设备 ⭐高标准农田\n\n"
            + "请直接输入问题，我会尽力解答！\n"
            + "💡提示: 当前为**本地知识库模式**，AI API Key未配置或无效。";
    }
}
