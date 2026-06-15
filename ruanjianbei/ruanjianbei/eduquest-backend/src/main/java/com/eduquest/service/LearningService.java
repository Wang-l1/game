package com.eduquest.service;

import com.eduquest.dto.*;
import com.eduquest.entity.*;
import com.eduquest.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LearningService {
    
    @Autowired
    private QuestionRepository questionRepository;
    
    @Autowired
    private TaskRepository taskRepository;
    
    @Autowired
    private UserProgressRepository userProgressRepository;
    
    @Autowired
    private UserService userService;
    
    public List<QuestionDTO> getQuestionsByTaskId(Long taskId) {
        return questionRepository.findByTaskId(taskId).stream()
                .map(this::convertToQuestionDTO)
                .collect(Collectors.toList());
    }
    
    public QuizResult submitQuiz(Long userId, QuizSubmission submission) {
        List<Question> questions = questionRepository.findByTaskId(submission.getTaskId());
        Task task = taskRepository.findById(submission.getTaskId())
                .orElseThrow(() -> new RuntimeException("Task not found"));
        
        int correctAnswers = 0;
        int totalScore = 0;
        
        for (AnswerDTO answer : submission.getAnswers()) {
            Question question = questions.stream()
                    .filter(q -> q.getId().equals(answer.getQuestionId()))
                    .findFirst()
                    .orElse(null);
            
            if (question != null && question.getCorrectAnswer().equals(answer.getAnswer())) {
                correctAnswers++;
                totalScore += question.getScoreWeight();
            }
        }
        
        int maxScore = questions.stream().mapToInt(Question::getScoreWeight).sum();
        int percentage = (totalScore * 100) / maxScore;
        boolean passed = percentage >= task.getPassingScore();
        
        // Save user progress
        UserProgress progress = userProgressRepository.findByUserIdAndTaskId(userId, submission.getTaskId())
                .orElse(new UserProgress());
        
        progress.setUserId(userId);
        progress.setTaskId(submission.getTaskId());
        progress.setScore(percentage);
        progress.setAttempts(progress.getAttempts() + 1);
        if (percentage > progress.getBestScore()) {
            progress.setBestScore(percentage);
        }
        
        if (passed && !progress.getIsCompleted()) {
            progress.setIsCompleted(true);
            progress.setCompletedAt(LocalDateTime.now());
            
            // Award experience and gold
            userService.updateUserProgress(userId, task.getRewardExperience(), task.getRewardGold());
        }
        
        userProgressRepository.save(progress);
        
        QuizResult result = new QuizResult();
        result.setScore(percentage);
        result.setTotalQuestions(questions.size());
        result.setCorrectAnswers(correctAnswers);
        result.setExperienceEarned(passed ? task.getRewardExperience() : 0);
        result.setGoldEarned(passed ? task.getRewardGold() : 0);
        result.setPassed(passed);
        result.setMessage(passed ? "Congratulations! You passed!" : "Keep practicing! You can do it!");
        
        return result;
    }
    
    private QuestionDTO convertToQuestionDTO(Question question) {
        QuestionDTO dto = new QuestionDTO();
        dto.setId(question.getId());
        dto.setTaskId(question.getTaskId());
        dto.setContent(question.getContent());
        dto.setQuestionType(question.getQuestionType());
        dto.setOptionA(question.getOptionA());
        dto.setOptionB(question.getOptionB());
        dto.setOptionC(question.getOptionC());
        dto.setOptionD(question.getOptionD());
        dto.setDifficulty(question.getDifficulty());
        dto.setScoreWeight(question.getScoreWeight());
        dto.setCategory(question.getCategory());
        return dto;
    }
}
