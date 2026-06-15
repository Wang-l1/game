package com.eduquest.service;

import com.eduquest.config.XunfeiAIConfig;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class XunfeiAIService {

    private final XunfeiAIConfig config;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    /**
     * 调用讯飞星辰Agent平台API（非流式响应）
     */
    public String chat(String userMessage) {
        try {
            String baseUrl = config.getBaseUrl();
            
            log.info("========== Xunfei Xingchen AI Request Start ==========");
            log.info("Config - apiKey: '{}'", config.getApiKey());
            log.info("Config - baseUrl: '{}'", baseUrl);
            log.info("Config - flowId: '{}'", config.getFlowId());

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Accept", "application/json");
            headers.set("Authorization", "Bearer " + config.getApiKey() + ":" + config.getApiSecret());

            // 星辰Agent平台请求体格式
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("flow_id", config.getFlowId());
            body.put("uid", "eduquest_user");
            body.put("parameters", Map.of("AGENT_USER_INPUT", userMessage));
            body.put("ext", Map.of("bot_id", "eduquest_bot", "caller", "workflow"));
            body.put("stream", false);

            String requestBody = objectMapper.writeValueAsString(body);
            log.info("Request body: {}", requestBody);

            HttpEntity<String> request = new HttpEntity<>(requestBody, headers);

            log.info("Sending POST request to: {}", baseUrl);

            // 发送请求
            ResponseEntity<byte[]> response = restTemplate.exchange(
                    baseUrl,
                    HttpMethod.POST,
                    request,
                    byte[].class
            );

            byte[] rawBytes = response.getBody();
            log.info("Response status: {}", response.getStatusCode());

            if (rawBytes == null || rawBytes.length == 0) {
                return "AI服务返回空响应";
            }

            String result = new String(rawBytes, java.nio.charset.StandardCharsets.UTF_8);
            log.info("Response content: {}", result);
            
            // 尝试解析JSON获取content字段
            try {
                JsonNode node = objectMapper.readTree(result);
                JsonNode choices = node.get("choices");
                if (choices != null && choices.isArray() && choices.size() > 0) {
                    JsonNode choice = choices.get(0);
                    // 星辰API返回的是delta字段，不是message
                    JsonNode delta = choice.get("delta");
                    if (delta != null) {
                        JsonNode content = delta.get("content");
                        if (content != null) {
                            return content.asText().trim();
                        }
                    }
                }
            } catch (Exception e) {
                log.debug("Response is not standard JSON or no choices field, returning raw response");
            }
            
            return result;

        } catch (org.springframework.web.client.HttpClientErrorException e) {
            String errorBody = e.getResponseBodyAsString();
            log.error("HttpClientErrorException: Status={}, Body={}", e.getStatusCode(), errorBody);
            return "AI服务调用失败: " + e.getStatusCode() + ": " + errorBody;
        } catch (Exception e) {
            log.error("Xunfei AI request error", e);
            return "AI服务调用失败: " + e.getMessage();
        }
    }

    /**
     * AI学习规划
     */
    public String learningPlan(String userLevel, String interests, String goals) {
        String prompt = String.format("用户等级：%s\n兴趣领域：%s\n学习目标：%s\n请为我制定一个详细的学习计划，包括学习路径、推荐资源和时间安排。",
                userLevel, interests, goals);
        return chat(prompt);
    }

    /**
     * AI任务生成
     */
    public String generateTask(String topic, String difficulty) {
        String prompt = String.format("主题：%s\n难度：%s\n请生成一个有趣的编程学习任务，包括任务描述、要求和完成步骤。",
                topic, difficulty);
        return chat(prompt);
    }

    /**
     * AI剧情生成
     */
    public String generateStory(String setting, String characters) {
        String prompt = String.format("场景：%s\n角色：%s\n请生成一段有趣的RPG游戏剧情对话。",
                setting, characters);
        return chat(prompt);
    }

    /**
     * 导师 Agent — 苏格拉底式引导，不直接给答案
     */
    public String mentorHint(String weakPoint, String questionContext, int playerLevel) {
        String prompt = String.format(
            "【角色设定】你是艾达大陆的苏格拉底式编程导师PyMaster，以问题引导学生思考，绝不直接给出答案。\n" +
            "【学生情况】等级：%d，正在学习：%s\n" +
            "【当前题目】%s\n" +
            "【任务】用2-3个启发性问题引导学生自己发现解题思路，语气温和鼓励，不超过80字。",
            playerLevel, weakPoint, questionContext);
        return chat(prompt);
    }

    /**
     * 剧情 Agent — RPG 世界观叙事者
     * 根据关卡ID生成专属剧情
     */
    public String nodeStory(String nodeId, String nodeName, String playerName, int completedCount) {
        // 关卡剧情主题配置
        String chapterTheme = getChapterTheme(nodeId);
        
        String prompt = String.format(
            "【角色设定】你是史诗奇幻RPG游戏的剧情叙事者，讲述Python大陆的冒险故事。\n" +
            "【关卡】%s（%s）\n" +
            "【主题】%s\n" +
            "【玩家】%s\n" +
            "【进度】已完成 %d 个关卡\n" +
            "【任务】为玩家写一段80字以内的进场剧情，融入魔法世界比喻，充满代入感和紧张感，末尾暗示挑战开始。",
            nodeId, nodeName, chapterTheme, playerName, completedCount);
        return chat(prompt);
    }
    
    /**
     * 根据关卡ID获取剧情主题
     */
    private String getChapterTheme(String nodeId) {
        return switch (nodeId) {
            case "chapter1" -> "神秘学园 - 数据水晶与混沌符文，变量与数据类型的奥秘";
            case "chapter2" -> "机械遗迹 - 永恒转动的齿轮机关，条件与循环的逻辑迷宫";
            case "chapter3" -> "奥术塔楼 - 咒语守护的魔法空间，函数与闭包的登塔之路";
            case "chapter4" -> "深渊宝库 - 宝石阵列与数据迷宫，列表与字典的宝藏世界";
            case "chapter5" -> "代码神殿 - Python奥义的最终试炼，类与对象的真理殿堂";
            default -> "Python森林的神秘区域";
        };
    }

    /**
     * 任务 Agent — 生成进阶代码题目，返回 JSON 数组
     * 根据关卡生成专属题目
     */
    public String generateAdvancedTasks(String topic, int playerLevel, String completedTopics) {
        String chapterSkills = getChapterSkills(topic);
        
        String prompt = String.format(
            "【角色设定】你是Python森林的关卡设计师，为冒险者生成编程挑战题目。\n" +
            "【关卡】%s\n" +
            "【等级】%d\n" +
            "【技能要求】%s\n" +
            "【已完成】%s\n" +
            "【要求】生成5道进阶选择题，题目要有代码块示例，考察真实Python知识。\n" +
            "严格按以下JSON格式返回，不要有任何其他文字：\n" +
            "[{\"question\":\"题目\",\"options\":[\"A\",\"B\",\"C\",\"D\"],\"answer\":0,\"explanation\":\"解析\"}]",
            topic, playerLevel, chapterSkills, 
            completedTopics == null || completedTopics.isEmpty() ? "无" : completedTopics);
        return chat(prompt);
    }
    
    /**
     * 根据关卡名称获取技能要求
     */
    private String getChapterSkills(String topic) {
        if (topic.contains("迷雾森林") || topic.contains("chapter1")) {
            return "变量命名规范、数据类型（int/str/float/bool）、类型转换函数（int()/str()/float()）、isinstance()、运算符使用";
        } else if (topic.contains("机械遗迹") || topic.contains("chapter2")) {
            return "条件判断（if/elif/else）、逻辑运算符（and/or/not）、短路运算、三元表达式、循环语句（for/while）、break/continue、列表推导式";
        } else if (topic.contains("奥术塔楼") || topic.contains("chapter3")) {
            return "函数定义与调用、参数传递（*args/**kwargs）、返回值、闭包、装饰器（@decorator）、lambda表达式、模块导入";
        } else if (topic.contains("深渊宝库") || topic.contains("chapter4")) {
            return "列表操作（append/pop/extend）、列表索引与切片、字典操作（get/keys/values/items）、集合与元组、列表推导式、字典推导式";
        } else if (topic.contains("代码神殿") || topic.contains("chapter5")) {
            return "类与对象、__init__构造方法、实例方法与self、类继承（class Child(Parent)）、多态、属性装饰器@property、魔术方法__str__";
        }
        return "Python基础与进阶语法";
    }

    /**
     * 规划 Agent — 个性化学习路线，基于用户真实数据
     */
    public String personalizedPlan(int level, String currentWorld, String weakPoints, String completedNodes) {
        String prompt = String.format(
            "【角色设定】你是专注Python学习的个性化教练，擅长制定因材施教的学习计划。\n" +
            "【学生档案】等级：%d | 当前区域：%s | 薄弱点：%s | 已完成节点：%s\n" +
            "【任务】制定本周个性化学习方案，格式如下（每项不超过30字）：\n" +
            "1. 当前阶段评估\n2. 优先突破的3个知识点\n3. 推荐练习方式\n4. 下一里程碑目标\n5. 一句鼓励",
            level, currentWorld,
            weakPoints.isEmpty() ? "暂无记录" : weakPoints,
            completedNodes.isEmpty() ? "暂无" : completedNodes);
        return chat(prompt);
    }
}