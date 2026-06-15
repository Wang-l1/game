package com.eduquest.repository;

import com.eduquest.entity.LearningPath;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface LearningPathRepository extends JpaRepository<LearningPath, Long> {
    
    List<LearningPath> findByIsPublishedTrue();
    
    List<LearningPath> findByDifficulty(String difficulty);
    
    List<LearningPath> findBySubject(String subject);
    
    List<LearningPath> findByOrderByEnrollmentCountDesc();
    
    List<LearningPath> findByOrderByRatingDesc();
}
