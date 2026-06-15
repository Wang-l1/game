package com.eduquest.controller;

import com.eduquest.dto.ApiResponse;
import com.eduquest.service.XunfeiAIService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/qa")
@RequiredArgsConstructor
public class QAController {
    
    private final XunfeiAIService xunfeiAIService;
    
    @PostMapping("/ask")
    public ResponseEntity<ApiResponse<Map<String, Object>>> askQuestion(@RequestBody Map<String, String> request) {
        try {
            String question = request.get("question");
            if (question == null || question.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(ApiResponse.error("问题不能为空"));
            }
            
            String response = xunfeiAIService.chat(question);
            
            Map<String, Object> result = Map.of(
                "answer", response,
                "source", "PyMaster",
                "references", new Object[0],
                "is_rag", false
            );
            
            return ResponseEntity.ok(ApiResponse.success(result));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("AI服务调用失败: " + e.getMessage()));
        }
    }
}
