package com.eduquest.controller;

import com.eduquest.dto.ApiResponse;
import com.eduquest.entity.Boss;
import com.eduquest.service.BossService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/boss")
@RequiredArgsConstructor
public class BossController {
    
    private final BossService bossService;
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<Boss>>> getAllBosses() {
        return ResponseEntity.ok(ApiResponse.success(bossService.getAllBosses()));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Boss>> getBossById(@PathVariable Long id) {
        Boss boss = bossService.getBossById(id);
        if (boss != null) {
            return ResponseEntity.ok(ApiResponse.success(boss));
        }
        return ResponseEntity.notFound().build();
    }
    
    @GetMapping("/world/{worldId}")
    public ResponseEntity<ApiResponse<List<Boss>>> getBossesByWorld(@PathVariable Long worldId) {
        return ResponseEntity.ok(ApiResponse.success(bossService.getBossesByWorld(worldId)));
    }
    
    @GetMapping("/level/{level}")
    public ResponseEntity<ApiResponse<List<Boss>>> getBossesByLevel(@PathVariable Integer level) {
        return ResponseEntity.ok(ApiResponse.success(bossService.getBossesByLevel(level)));
    }
    
    @PostMapping
    public ResponseEntity<ApiResponse<Boss>> createBoss(@RequestBody Boss boss) {
        return ResponseEntity.ok(ApiResponse.success(bossService.createBoss(boss)));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Boss>> updateBoss(@PathVariable Long id, @RequestBody Boss boss) {
        Boss updated = bossService.updateBoss(id, boss);
        if (updated != null) {
            return ResponseEntity.ok(ApiResponse.success(updated));
        }
        return ResponseEntity.notFound().build();
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteBoss(@PathVariable Long id) {
        bossService.deleteBoss(id);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}
