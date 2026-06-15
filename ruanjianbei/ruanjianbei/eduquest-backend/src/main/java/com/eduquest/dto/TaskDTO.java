package com.eduquest.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskDTO {
    private Long id;
    private Long worldId;
    private String name;
    private String description;
    private String taskType;
    private Integer taskOrder;
    private Integer requiredLevel;
    private Boolean isCompleted;
    private Boolean isUnlocked;
    private String difficulty;
    private Integer rewardExperience;
    private Integer rewardGold;
    private Integer estimatedTime;
    private String contentUrl;
    private Integer passingScore;
}
