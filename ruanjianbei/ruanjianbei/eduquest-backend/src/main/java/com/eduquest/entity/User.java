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
@Table(name = "users")
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String username;
    
    @Column(unique = true, nullable = false)
    private String email;
    
    @Column(nullable = false)
    private String password;
    
    private String nickname;
    
    @Column(name = "avatar_url")
    private String avatarUrl;
    
    @Column(name = "experience_points")
    private Integer experiencePoints = 0;
    
    @Column(name = "level")
    private Integer level = 1;
    
    @Column(name = "health_points")
    private Integer healthPoints = 100;
    
    @Column(name = "mana_points")
    private Integer manaPoints = 100;
    
    @Column(name = "gold")
    private Integer gold = 0;
    
    @Column(name = "current_world_id")
    private Long currentWorldId;
    
    @Column(name = "current_task_id")
    private Long currentTaskId;
    
    @Column(name = "selected_character")
    private String selectedCharacter = "1 Snake";

    @Column(name = "is_active")
    private Boolean isActive = true;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
