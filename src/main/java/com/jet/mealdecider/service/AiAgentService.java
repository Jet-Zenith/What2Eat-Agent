package com.jet.mealdecider.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jet.mealdecider.model.Meal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import org.springframework.beans.factory.annotation.Value;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor // 自动注入下面的 MealService 和 ObjectMapper
public class AiAgentService {

    private final MealService mealService;
    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate = new RestTemplate();

    private static final String AI_API_URL = "https://open.bigmodel.cn/api/paas/v4/chat/completions";
    @Value("${ai.zhipu.api-key}")
    private String API_KEY;

    public String chatWithAgent(String userCommand) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(API_KEY);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "glm-4-flash");
            // 将菜单上下文喂给 AI
            requestBody.put("messages", Collections.singletonList(
                    Map.of("role", "user", "content", userCommand + "。当前菜单包含：" + mealService.getMenuContextForAi())
            ));

            requestBody.put("tools", buildTools());
            requestBody.put("tool_choice", "auto");

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
            ResponseEntity<Map> response = restTemplate.postForEntity(AI_API_URL, request, Map.class);

            Map<String, Object> body = response.getBody();
            List<Map<String, Object>> choices = (List<Map<String, Object>>) body.get("choices");
            Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");

            // 拦截并执行函数
            if (message.containsKey("tool_calls")) {
                List<Map<String, Object>> toolCalls = (List<Map<String, Object>>) message.get("tool_calls");
                Map<String, Object> function = (Map<String, Object>) toolCalls.get(0).get("function");
                return executeLocalFunction(function.get("name").toString(), function.get("arguments").toString());
            }

            Object content = message.get("content");
            return content != null ? content.toString() : "AI 未返回有效内容。";

        } catch (Exception e) {
            return "Agent 运行出错：" + e.getMessage();
        }
    }

    private List<Map<String, Object>> buildTools() {
        // 🌟 Java 21 魔法：使用三引号 """ 直接写原生 JSON，拒绝 Map 嵌套地狱！
        // 以后想加什么工具，直接把 API 文档里的 JSON 复制粘贴进来就行，极致清爽。
        String toolsJson = """
        [
            {
                "type": "function",
                "function": {
                    "name": "add_meal",
                    "description": "当用户想录入、添加、想吃某个新菜品时调用此功能",
                    "parameters": {
                        "type": "object",
                        "properties": {
                            "name": { "type": "string", "description": "菜品名称" },
                            "category": { "type": "string", "description": "菜品分类，如：中餐、快餐等" }
                        },
                        "required": ["name", "category"]
                    }
                }
            },
            {
                "type": "function",
                "function": {
                    "name": "delete_meal",
                    "description": "当用户想删除、不想吃、移除某个菜品时调用此功能",
                    "parameters": {
                        "type": "object",
                        "properties": {
                            "id": { "type": "integer", "description": "要删除的菜品ID" }
                        },
                        "required": ["id"]
                    }
                }
            }
        ]
        """;

        try {
            // 利用已经注入的 ObjectMapper，一行代码把优雅的 JSON 字符串变成 List<Map>
            return objectMapper.readValue(toolsJson, List.class);
        } catch (Exception e) {
            log.error("读取 .skill 技能文件失败，请检查 JSON 格式！", e);
            throw new RuntimeException("构建 AI 工具说明书失败", e);
        }
    }

    private String executeLocalFunction(String funcName, String argsJson) throws Exception {
        Map<String, Object> args = objectMapper.readValue(argsJson, Map.class);

        log.info("AI 准备调用本地工具: [{}]，参数: {}", funcName, argsJson);

        if ("add_meal".equals(funcName)) {
            String name = args.get("name").toString();
            String category = args.get("category") != null ? args.get("category").toString() : "未分类";
            mealService.addMeal(new Meal(name, category)); // 调用基础服务
            return "Agent 已成功录入：【" + name + "】！";
        }
        else if ("delete_meal".equals(funcName)) {
            Long id = Long.parseLong(args.get("id").toString());
            mealService.deleteMeal(id); // 调用基础服务
            return "Agent 已成功删除 ID 为 " + id + " 的美食！";
        }
        return "未知技能：" + funcName;
    }
}