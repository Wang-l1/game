package com.eduquest.controller;

import com.eduquest.dto.ApiResponse;
import com.eduquest.entity.World;
import com.eduquest.repository.WorldRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/map")
@RequiredArgsConstructor
public class MapController {

    private final WorldRepository worldRepository;

    @RequestMapping(value = "/nodes", method = {RequestMethod.GET, RequestMethod.POST})
    public ResponseEntity<ApiResponse<Object>> getMapNodes(@RequestBody(required = false) Map<String, Object> body) {
        Map<String, Object> defaultConfig = new HashMap<>();
        defaultConfig.put("nodes", List.of());
        return ResponseEntity.ok(ApiResponse.success(defaultConfig));
    }

    @PostMapping("/npc/dialogue")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getNpcDialogue(@RequestBody Map<String, Object> request) {
        String npcRole = (String) request.getOrDefault("npcRole", "");
        String[] dialogues = {
            "欢迎来到Python森林，冒险者！这里充满了神奇的代码魔法。",
            "继续努力！每一行代码都是通往大师之路的阶梯。",
            "遇到困难不要气馁，Bug是最好的老师！"
        };
        int idx = Math.abs(npcRole.hashCode()) % dialogues.length;
        return ResponseEntity.ok(ApiResponse.success(Map.of(
            "dialogue", dialogues[idx],
            "options", List.of()
        )));
    }
}
