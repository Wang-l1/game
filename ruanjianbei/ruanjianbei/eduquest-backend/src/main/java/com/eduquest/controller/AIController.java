package com.eduquest.controller;

import com.eduquest.dto.ApiResponse;
import com.eduquest.service.XunfeiAIService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
public class AIController {

    private final XunfeiAIService xunfeiAIService;

    // 世界技术关键词映射
    private static final Map<String, String> WORLD_KEYWORDS = Map.of(
        "Python森林", "变量、函数、列表、循环、条件判断",
        "数据山脉", "数组、排序算法、查找、时间复杂度",
        "SQL王国", "查询语句、表连接、事务、索引优化",
        "机器学习谷", "模型训练、特征工程、梯度下降、过拟合",
        "深度领域", "神经网络、反向传播、激活函数、卷积层",
        "项目实战城", "架构设计、CI/CD、单元测试、API设计"
    );

    @PostMapping("/qa/ask")
    public ResponseEntity<ApiResponse<String>> askQuestion(@RequestBody Map<String, String> request) {
        try {
            String response = xunfeiAIService.chat(request.get("question"));
            return ResponseEntity.ok(ApiResponse.success(response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("AI服务调用失败: " + e.getMessage()));
        }
    }

    @PostMapping("/story/generate")
    public ResponseEntity<ApiResponse<String>> generateStory(@RequestBody Map<String, String> request) {
        try {
            String response = xunfeiAIService.generateStory(request.get("worldName"), request.get("characterName"));
            return ResponseEntity.ok(ApiResponse.success(response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("剧情生成失败: " + e.getMessage()));
        }
    }

    @PostMapping("/task/generate")
    public ResponseEntity<ApiResponse<String>> generateTask(@RequestBody Map<String, String> request) {
        try {
            String response = xunfeiAIService.generateTask(request.get("userLevel"), request.get("subject"));
            return ResponseEntity.ok(ApiResponse.success(response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("任务生成失败: " + e.getMessage()));
        }
    }

    @PostMapping("/learning/plan")
    public ResponseEntity<ApiResponse<String>> planLearning(@RequestBody Map<String, String> request) {
        try {
            String response = xunfeiAIService.learningPlan(request.get("userLevel"), request.get("interests"), request.get("goals"));
            return ResponseEntity.ok(ApiResponse.success(response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("学习规划失败: " + e.getMessage()));
        }
    }

    // ===== 新增：AI伴侣上下文提示 =====
    @PostMapping("/companion/context")
    public ResponseEntity<ApiResponse<String>> getCompanionContext(@RequestBody Map<String, Object> request) {
        try {
            String worldName = (String) request.getOrDefault("worldName", "艾达大陆");
            int level = request.get("playerLevel") != null ? ((Number) request.get("playerLevel")).intValue() : 1;
            @SuppressWarnings("unchecked")
            List<String> errors = (List<String>) request.getOrDefault("recentErrors", List.of());
            String errorsStr = errors.isEmpty() ? "暂无" : String.join("、", errors);
            String prompt = String.format(
                "你是艾达大陆的AI导师PyMaster。玩家当前在【%s】，等级%d，最近错题：%s。" +
                "请用30字以内给出一条针对性的、鼓励性的学习提示，语气轻松活泼，像游戏导师说话。",
                worldName, level, errorsStr
            );
            String response = xunfeiAIService.chat(prompt);
            return ResponseEntity.ok(ApiResponse.success(response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("获取提示失败: " + e.getMessage()));
        }
    }

    // ===== 新增：AI世界剧情（基础版 vs 进阶版） =====
    @PostMapping("/story/world")
    public ResponseEntity<ApiResponse<String>> getWorldStory(@RequestBody Map<String, Object> request) {
        try {
            String worldName = (String) request.getOrDefault("worldName", "Python森林");
            String playerName = (String) request.getOrDefault("playerName", "冒险者");
            boolean isAdvanced = Boolean.TRUE.equals(request.get("isAdvanced"));
            String keywords = WORLD_KEYWORDS.getOrDefault(worldName, "编程知识");

            String prompt = isAdvanced
                ? String.format(
                    "用史诗奇幻风格，为勇士【%s】踏入【%s】写一段150字的开场剧情。" +
                    "将以下技术概念融入魔法世界比喻：%s。" +
                    "例如：'函数'='魔法咒语卷轴'，'列表'='藤蔓阵列'，'循环'='时间回廊'。要有代入感，末尾留下悬念。",
                    playerName, worldName, keywords)
                : String.format(
                    "用轻松幽默的游戏旁白风格，为玩家【%s】进入【%s】写一段100字的开场剧情。" +
                    "避免技术术语，像手游新手引导一样有趣，语气轻松，末尾鼓励玩家开始冒险。",
                    playerName, worldName);

            String response = xunfeiAIService.generateStory(worldName, playerName);
            // 用自定义prompt覆盖
            String storyResponse = xunfeiAIService.chat(prompt);
            return ResponseEntity.ok(ApiResponse.success(storyResponse));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("剧情生成失败: " + e.getMessage()));
        }
    }

    // ===== 新增：自适应任务生成 =====
    @PostMapping("/task/adaptive")
    public ResponseEntity<ApiResponse<String>> getAdaptiveTask(@RequestBody Map<String, Object> request) {
        try {
            String worldName = (String) request.getOrDefault("worldName", "Python森林");
            int level = request.get("playerLevel") != null ? ((Number) request.get("playerLevel")).intValue() : 1;
            @SuppressWarnings("unchecked")
            List<String> weakPoints = (List<String>) request.getOrDefault("weakPoints", List.of());
            String weakStr = weakPoints.isEmpty() ? WORLD_KEYWORDS.getOrDefault(worldName, "基础知识") : String.join("、", weakPoints);
            String prompt = String.format(
                "为【%s】中等级%d的学习者生成3道选择题，重点考察薄弱知识点：%s。" +
                "严格按以下JSON数组格式返回，不要有其他内容：\n" +
                "[{\"question\":\"题目\",\"options\":[\"A\",\"B\",\"C\",\"D\"],\"answer\":0,\"explanation\":\"解析\"}]",
                worldName, level, weakStr
            );
            String response = xunfeiAIService.chat(prompt);
            return ResponseEntity.ok(ApiResponse.success(response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("自适应任务生成失败: " + e.getMessage()));
        }
    }

    // ===== 学习分析与规划 =====
    @GetMapping("/learning/analysis")
    public ResponseEntity<ApiResponse<String>> getLearningAnalysis(
            @RequestParam(defaultValue = "1") int playerLevel,
            @RequestParam(defaultValue = "Python森林") String currentWorld,
            @RequestParam(defaultValue = "") String weakPoints) {
        try {
            String prompt = String.format(
                "分析学习者数据并制定个性化学习规划：\n" +
                "- 当前等级：%d\n- 当前区域：%s\n- 薄弱点：%s\n\n" +
                "请按以下格式输出：\n1. 当前阶段评估（2句话）\n2. 本周重点突破（3个具体知识点）\n3. 推荐学习路径（下一步行动）\n4. 鼓励语（1句话）",
                playerLevel, currentWorld, weakPoints.isEmpty() ? "暂无记录" : weakPoints
            );
            String response = xunfeiAIService.learningPlan(String.valueOf(playerLevel), currentWorld, weakPoints);
            return ResponseEntity.ok(ApiResponse.success(response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("学习分析失败: " + e.getMessage()));
        }
    }

    // ===== 新增：导师 Agent — 苏格拉底式提示 =====
    @PostMapping("/mentor/hint")
    public ResponseEntity<ApiResponse<String>> getMentorHint(@RequestBody Map<String, Object> request) {
        try {
            String weakPoint = (String) request.getOrDefault("weakPoint", "Python基础");
            String questionContext = (String) request.getOrDefault("questionContext", "");
            int level = request.get("playerLevel") != null ? ((Number) request.get("playerLevel")).intValue() : 1;
            String response = xunfeiAIService.mentorHint(weakPoint, questionContext, level);
            return ResponseEntity.ok(ApiResponse.success(response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("导师提示失败: " + e.getMessage()));
        }
    }

    // ===== 新增：剧情 Agent — 节点进场故事 =====
    @PostMapping("/story/node")
    public ResponseEntity<ApiResponse<String>> getNodeStory(@RequestBody Map<String, Object> request) {
        try {
            String nodeId = (String) request.getOrDefault("nodeId", "variable");
            String nodeName = (String) request.getOrDefault("nodeName", "未知区域");
            String playerName = (String) request.getOrDefault("playerName", "冒险者");
            int completed = request.get("completedCount") != null ? ((Number) request.get("completedCount")).intValue() : 0;
            String response = xunfeiAIService.nodeStory(nodeId, nodeName, playerName, completed);
            return ResponseEntity.ok(ApiResponse.success(response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("节点剧情生成失败: " + e.getMessage()));
        }
    }

    // ===== 新增：任务 Agent — 进阶代码题目 =====
    @PostMapping("/task/advanced")
    public ResponseEntity<ApiResponse<String>> getAdvancedTasks(@RequestBody Map<String, Object> request) {
        try {
            String topic = (String) request.getOrDefault("topic", "Python进阶");
            int level = request.get("playerLevel") != null ? ((Number) request.get("playerLevel")).intValue() : 1;
            String completedTopics = (String) request.getOrDefault("completedTopics", "");
            String response = xunfeiAIService.generateAdvancedTasks(topic, level, completedTopics);
            return ResponseEntity.ok(ApiResponse.success(response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("进阶题目生成失败: " + e.getMessage()));
        }
    }

    // ===== 新增：规划 Agent — 个性化学习路线 =====
    @PostMapping("/plan/personalized")
    public ResponseEntity<ApiResponse<String>> getPersonalizedPlan(@RequestBody Map<String, Object> request) {
        try {
            int level = request.get("level") != null ? ((Number) request.get("level")).intValue() : 1;
            String currentWorld = (String) request.getOrDefault("currentWorld", "Python森林");
            String weakPoints = (String) request.getOrDefault("weakPoints", "");
            String completedNodes = (String) request.getOrDefault("completedNodes", "");
            String response = xunfeiAIService.personalizedPlan(level, currentWorld, weakPoints, completedNodes);
            return ResponseEntity.ok(ApiResponse.success(response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("个性化规划失败: " + e.getMessage()));
        }
    }
}
