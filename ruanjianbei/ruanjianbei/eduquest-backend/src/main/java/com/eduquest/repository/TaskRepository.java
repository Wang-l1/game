package com.eduquest.repository;

import com.eduquest.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    
    List<Task> findByWorldIdOrderByTaskOrder(Long worldId);
    
    List<Task> findByIsCompleted(Boolean isCompleted);
    
    List<Task> findByDifficulty(String difficulty);
    
    List<Task> findByTaskType(String taskType);
    
    List<Task> findByRequiredLevelLessThanEqual(Integer level);
}
