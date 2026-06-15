package com.eduquest.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "achievements")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Achievement {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String name;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    private String icon;
    
    @Builder.Default
    private Integer rewardExp = 0;
    
    @Builder.Default
    private Integer rewardGold = 0;
    
    @Column(nullable = false)
    @Builder.Default
    private Integer requirement = 0;
    
    @Column(nullable = false)
    @Builder.Default
    private String type = "general";
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;
}
