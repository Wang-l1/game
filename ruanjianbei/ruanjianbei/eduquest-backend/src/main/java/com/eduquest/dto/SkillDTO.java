package com.eduquest.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SkillDTO {
    private Long id;
    private String name;
    private String description;
    private String skillType;
    private String imageUrl;
    private Integer manaCost;
    private Integer damage;
    private Integer healing;
    private Integer cooldown;
    private Integer requiredLevel;
    private Integer skillPointsCost;
    private Boolean isUnlocked;
    private String skillTreeBranch;
}
