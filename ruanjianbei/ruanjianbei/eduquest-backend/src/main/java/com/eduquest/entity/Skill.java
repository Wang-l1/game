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
@Table(name = "skills")
public class Skill {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "skill_type")
    private String skillType = "ATTACK"; // ATTACK, DEFENSE, SUPPORT
    
    @Column(name = "image_url")
    private String imageUrl;
    
    @Column(name = "mana_cost")
    private Integer manaCost = 10;
    
    @Column(name = "damage")
    private Integer damage = 0;
    
    @Column(name = "healing")
    private Integer healing = 0;
    
    @Column(name = "cooldown")
    private Integer cooldown = 3; // turns
    
    @Column(name = "required_level")
    private Integer requiredLevel = 1;
    
    @Column(name = "skill_points_cost")
    private Integer skillPointsCost = 1;
    
    @Column(name = "is_unlocked")
    private Boolean isUnlocked = false;
    
    @Column(name = "skill_tree_branch")
    private String skillTreeBranch; // ATTACK, DEFENSE, MAGIC
    
    @Column(name = "parent_skill_id")
    private Long parentSkillId;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
