package com.eduquest.repository;

import com.eduquest.entity.UserProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserProgressRepository extends JpaRepository<UserProgress, Long> {
    
    List<UserProgress> findByUserId(Long userId);
    
    Optional<UserProgress> findByUserIdAndTaskId(Long userId, Long taskId);
    
    List<UserProgress> findByUserIdAndIsCompleted(Long userId, Boolean isCompleted);
    
    List<UserProgress> findByUserIdAndWorldId(Long userId, Long worldId);
}
