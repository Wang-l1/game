package com.eduquest.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "user_progress")
public class UserProgress {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @Column(name = "world_id")
    private Long worldId;
    
    @Column(name = "task_id")
    private Long taskId;
    
    @Column(name = "is_completed")
    private Boolean isCompleted = false;
    
    @Column(name = "score")
    private Integer score;
    
    @Column(name = "attempts")
    private Integer attempts = 0;
    
    @Column(name = "best_score")
    private Integer bestScore = 0;
    
    @Column(name = "time_spent")
    private Integer timeSpent = 0; // seconds
    
    @Column(name = "started_at")
    private LocalDateTime startedAt;
    
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        startedAt = LocalDateTime.now();
    }
}
