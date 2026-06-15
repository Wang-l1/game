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
@Table(name = "characters")
public class Character {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "character_type")
    private String characterType = "MONSTER"; // MONSTER, NPC, BOSS
    
    @Column(name = "image_url")
    private String imageUrl;
    
    @Column(name = "health_points")
    private Integer healthPoints = 100;
    
    @Column(name = "attack_power")
    private Integer attackPower = 10;
    
    @Column(name = "defense")
    private Integer defense = 5;
    
    @Column(name = "level")
    private Integer level = 1;
    
    @Column(name = "experience_reward")
    private Integer experienceReward = 50;
    
    @Column(name = "gold_reward")
    private Integer goldReward = 20;
    
    @Column(name = "skill_ids")
    private String skillIds; // JSON array of skill IDs
    
    @Column(name = "is_boss")
    private Boolean isBoss = false;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
