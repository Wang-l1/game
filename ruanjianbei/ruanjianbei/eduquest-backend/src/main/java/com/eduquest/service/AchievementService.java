package com.eduquest.service;

import com.eduquest.entity.Achievement;
import com.eduquest.repository.AchievementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AchievementService {
    
    private final AchievementRepository achievementRepository;
    
    public List<Achievement> getAllAchievements() {
        return achievementRepository.findByActiveTrue();
    }
    
    public Achievement getAchievementById(Long id) {
        return achievementRepository.findById(id).orElse(null);
    }
    
    public Achievement createAchievement(Achievement achievement) {
        return achievementRepository.save(achievement);
    }
    
    public Achievement updateAchievement(Long id, Achievement achievementDetails) {
        Achievement achievement = achievementRepository.findById(id).orElse(null);
        if (achievement != null) {
            achievement.setName(achievementDetails.getName());
            achievement.setDescription(achievementDetails.getDescription());
            achievement.setIcon(achievementDetails.getIcon());
            achievement.setRewardExp(achievementDetails.getRewardExp());
            achievement.setRewardGold(achievementDetails.getRewardGold());
            achievement.setRequirement(achievementDetails.getRequirement());
            achievement.setType(achievementDetails.getType());
            return achievementRepository.save(achievement);
        }
        return null;
    }
    
    public void deleteAchievement(Long id) {
        achievementRepository.deleteById(id);
    }
}
