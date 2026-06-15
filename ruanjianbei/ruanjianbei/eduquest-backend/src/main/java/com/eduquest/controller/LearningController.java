package com.eduquest.controller;

import com.eduquest.dto.*;
import com.eduquest.service.LearningService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/learning")
@RequiredArgsConstructor
public class LearningController {
    
    @Autowired
    private LearningService learningService;
    
    @GetMapping("/questions/{taskId}")
    public ResponseEntity<ApiResponse<List<QuestionDTO>>> getQuestionsByTaskId(@PathVariable Long taskId) {
        List<QuestionDTO> questions = learningService.getQuestionsByTaskId(taskId);
        return ResponseEntity.ok(ApiResponse.success(questions));
    }
    
    @PostMapping("/submit")
    public ResponseEntity<ApiResponse<QuizResult>> submitQuiz(
            @RequestParam Long userId,
            @RequestBody QuizSubmission submission) {
        try {
            QuizResult result = learningService.submitQuiz(userId, submission);
            return ResponseEntity.ok(ApiResponse.success(result));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
