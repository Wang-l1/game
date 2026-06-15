package com.eduquest.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
    private Long id;
    private String username;
    private String email;
    private String nickname;
    private String avatarUrl;
    private Integer experiencePoints;
    private Integer level;
    private Integer healthPoints;
    private Integer manaPoints;
    private Integer gold;
    private Long currentWorldId;
    private Long currentTaskId;
    private String selectedCharacter;
}
