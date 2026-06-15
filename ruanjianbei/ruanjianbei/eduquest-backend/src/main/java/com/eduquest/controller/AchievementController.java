package com.eduquest.controller;

import com.eduquest.dto.ApiResponse;
import com.eduquest.entity.Achievement;
import com.eduquest.service.AchievementService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/achievements")
@RequiredArgsConstructor
public class AchievementController {
    
    private final AchievementService achievementService;
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<Achievement>>> getAllAchievements() {
        return ResponseEntity.ok(ApiResponse.success(achievementService.getAllAchievements()));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Achievement>> getAchievementById(@PathVariable Long id) {
        Achievement achievement = achievementService.getAchievementById(id);
        if (achievement != null) {
            return ResponseEntity.ok(ApiResponse.success(achievement));
        }
        return ResponseEntity.notFound().build();
    }
    
    @PostMapping
    public ResponseEntity<ApiResponse<Achievement>> createAchievement(@RequestBody Achievement achievement) {
        return ResponseEntity.ok(ApiResponse.success(achievementService.createAchievement(achievement)));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Achievement>> updateAchievement(@PathVariable Long id, @RequestBody Achievement achievement) {
        Achievement updated = achievementService.updateAchievement(id, achievement);
        if (updated != null) {
            return ResponseEntity.ok(ApiResponse.success(updated));
        }
        return ResponseEntity.notFound().build();
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAchievement(@PathVariable Long id) {
        achievementService.deleteAchievement(id);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}
