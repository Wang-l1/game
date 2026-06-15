package com.eduquest.controller;

import com.eduquest.dto.ApiResponse;
import com.eduquest.entity.NPC;
import com.eduquest.service.NPCService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/npc")
@RequiredArgsConstructor
public class NPCController {
    
    private final NPCService npcService;
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<NPC>>> getAllNPCs() {
        return ResponseEntity.ok(ApiResponse.success(npcService.getAllNPCs()));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<NPC>> getNPCById(@PathVariable Long id) {
        NPC npc = npcService.getNPCById(id);
        if (npc != null) {
            return ResponseEntity.ok(ApiResponse.success(npc));
        }
        return ResponseEntity.notFound().build();
    }
    
    @GetMapping("/world/{worldId}")
    public ResponseEntity<ApiResponse<List<NPC>>> getNPCsByWorld(@PathVariable Long worldId) {
        return ResponseEntity.ok(ApiResponse.success(npcService.getNPCsByWorld(worldId)));
    }
    
    @PostMapping
    public ResponseEntity<ApiResponse<NPC>> createNPC(@RequestBody NPC npc) {
        return ResponseEntity.ok(ApiResponse.success(npcService.createNPC(npc)));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<NPC>> updateNPC(@PathVariable Long id, @RequestBody NPC npc) {
        NPC updated = npcService.updateNPC(id, npc);
        if (updated != null) {
            return ResponseEntity.ok(ApiResponse.success(updated));
        }
        return ResponseEntity.notFound().build();
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteNPC(@PathVariable Long id) {
        npcService.deleteNPC(id);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}
