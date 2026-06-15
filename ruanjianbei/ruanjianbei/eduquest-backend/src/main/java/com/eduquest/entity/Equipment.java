package com.eduquest.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "equipment")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Equipment {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    private String icon;
    
    @Column(nullable = false)
    private String type;
    
    @Builder.Default
    private Integer levelRequirement = 1;
    
    @Builder.Default
    private Integer attackBonus = 0;
    
    @Builder.Default
    private Integer defenseBonus = 0;
    
    @Builder.Default
    private Integer healthBonus = 0;
    
    @Builder.Default
    private Integer speedBonus = 0;
    
    @Builder.Default
    private Integer price = 0;
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;
}
