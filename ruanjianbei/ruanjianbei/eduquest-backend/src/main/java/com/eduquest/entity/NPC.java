package com.eduquest.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "npc")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NPC {
    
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
    private String positionX;
    
    @Column(nullable = false)
    private String positionY;
    
    @Column(columnDefinition = "TEXT")
    private String dialogue;
    
    @Column(columnDefinition = "TEXT")
    private String questHint;
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;
}
