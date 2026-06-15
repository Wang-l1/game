package com.eduquest.controller;

import com.eduquest.dto.ApiResponse;
import com.eduquest.dto.WorldDTO;
import com.eduquest.service.WorldService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/worlds")
@RequiredArgsConstructor
public class WorldController {
    
    @Autowired
    private WorldService worldService;
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<WorldDTO>>> getAllWorlds() {
        List<WorldDTO> worlds = worldService.getAllWorlds();
        return ResponseEntity.ok(ApiResponse.success(worlds));
    }
    
    @GetMapping("/unlocked")
    public ResponseEntity<ApiResponse<List<WorldDTO>>> getUnlockedWorlds() {
        List<WorldDTO> worlds = worldService.getUnlockedWorlds();
        return ResponseEntity.ok(ApiResponse.success(worlds));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<WorldDTO>> getWorldById(@PathVariable Long id) {
        try {
            WorldDTO world = worldService.getWorldById(id);
            return ResponseEntity.ok(ApiResponse.success(world));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @PostMapping
    public ResponseEntity<ApiResponse<WorldDTO>> createWorld(@RequestBody WorldDTO worldDTO) {
        WorldDTO world = worldService.createWorld(worldDTO);
        return ResponseEntity.ok(ApiResponse.success("World created", world));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<WorldDTO>> updateWorld(
            @PathVariable Long id,
            @RequestBody WorldDTO worldDTO) {
        try {
            WorldDTO world = worldService.updateWorld(id, worldDTO);
            return ResponseEntity.ok(ApiResponse.success("World updated", world));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteWorld(@PathVariable Long id) {
        worldService.deleteWorld(id);
        return ResponseEntity.ok(ApiResponse.success("World deleted", null));
    }
}
