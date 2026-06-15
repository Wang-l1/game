package com.eduquest.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "boss")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Boss {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    private String avatar;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "world_id")
    private World world;
    
    @Column(nullable = false)
    @Builder.Default
    private Integer maxHealth = 100;
    
    @Column(nullable = false)
    @Builder.Default
    private Integer attack = 10;
    
    @Column(nullable = false)
    @Builder.Default
    private Integer defense = 5;
    
    @Column(nullable = false)
    @Builder.Default
    private Integer level = 1;
    
    @Builder.Default
    private Integer rewardExp = 100;
    
    @Builder.Default
    private Integer rewardGold = 50;
    
    @Builder.Default
    private Integer rewardItemId = 0;
    
    @Column(columnDefinition = "TEXT")
    private String skills;
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;
}
