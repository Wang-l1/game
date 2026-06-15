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
@Table(name = "learning_paths")
public class LearningPath {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "subject")
    private String subject;
    
    @Column(name = "difficulty")
    private String difficulty = "BEGINNER"; // BEGINNER, INTERMEDIATE, ADVANCED
    
    @Column(name = "estimated_hours")
    private Integer estimatedHours = 10;
    
    @Column(name = "task_ids")
    private String taskIds; // JSON array of task IDs in order
    
    @Column(name = "is_published")
    private Boolean isPublished = true;
    
    @Column(name = "enrollment_count")
    private Integer enrollmentCount = 0;
    
    @Column(name = "rating")
    private Double rating = 0.0;
    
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
