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
@Table(name = "worlds")
public class World {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "image_url")
    private String imageUrl;
    
    @Column(name = "required_level")
    private Integer requiredLevel = 1;
    
    @Column(name = "world_order")
    private Integer worldOrder = 1;
    
    @Column(name = "total_tasks")
    private Integer totalTasks = 0;
    
    @Column(name = "completed_tasks")
    private Integer completedTasks = 0;
    
    @Column(name = "is_unlocked")
    private Boolean isUnlocked = false;
    
    @Column(name = "difficulty")
    private String difficulty = "EASY"; // EASY, MEDIUM, HARD, BOSS
    
    @Column(name = "reward_experience")
    private Integer rewardExperience = 100;
    
    @Column(name = "reward_gold")
    private Integer rewardGold = 50;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
