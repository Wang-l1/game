package com.eduquest.repository;

import com.eduquest.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {
    
    List<Question> findByTaskId(Long taskId);
    
    List<Question> findByDifficulty(String difficulty);
    
    List<Question> findByCategory(String category);
    
    List<Question> findByQuestionType(String questionType);
}
