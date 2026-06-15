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
@Table(name = "tasks")
public class Task {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "world_id", nullable = false)
    private Long worldId;
    
    @Column(nullable = false)
    private String name;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "task_type")
    private String taskType = "LEARNING"; // LEARNING, QUIZ, BATTLE, EXPLORATION
    
    @Column(name = "task_order")
    private Integer taskOrder = 1;
    
    @Column(name = "required_level")
    private Integer requiredLevel = 1;
    
    @Column(name = "is_completed")
    private Boolean isCompleted = false;
    
    @Column(name = "is_unlocked")
    private Boolean isUnlocked = false;
    
    @Column(name = "difficulty")
    private String difficulty = "EASY";
    
    @Column(name = "reward_experience")
    private Integer rewardExperience = 50;
    
    @Column(name = "reward_gold")
    private Integer rewardGold = 20;
    
    @Column(name = "estimated_time")
    private Integer estimatedTime = 15; // minutes
    
    @Column(name = "content_url")
    private String contentUrl;
    
    @Column(name = "passing_score")
    private Integer passingScore = 60;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
