package com.eduquest.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QuizResult {
    private Integer score;
    private Integer totalQuestions;
    private Integer correctAnswers;
    private Integer experienceEarned;
    private Integer goldEarned;
    private Boolean passed;
    private String message;
}
