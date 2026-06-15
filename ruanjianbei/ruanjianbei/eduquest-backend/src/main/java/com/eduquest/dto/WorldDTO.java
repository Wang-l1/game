package com.eduquest.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WorldDTO {
    private Long id;
    private String name;
    private String description;
    private String imageUrl;
    private Integer requiredLevel;
    private Integer worldOrder;
    private Integer totalTasks;
    private Integer completedTasks;
    private Boolean isUnlocked;
    private String difficulty;
    private Integer rewardExperience;
    private Integer rewardGold;
}
