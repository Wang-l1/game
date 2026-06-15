package com.eduquest.controller;

import com.eduquest.dto.ApiResponse;
import com.eduquest.dto.SkillDTO;
import com.eduquest.service.SkillService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/skills")
@RequiredArgsConstructor
public class SkillController {
    
    @Autowired
    private SkillService skillService;
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<SkillDTO>>> getAllSkills() {
        List<SkillDTO> skills = skillService.getAllSkills();
        return ResponseEntity.ok(ApiResponse.success(skills));
    }
    
    @GetMapping("/branch/{branch}")
    public ResponseEntity<ApiResponse<List<SkillDTO>>> getSkillsByBranch(@PathVariable String branch) {
        List<SkillDTO> skills = skillService.getSkillsByBranch(branch);
        return ResponseEntity.ok(ApiResponse.success(skills));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SkillDTO>> getSkillById(@PathVariable Long id) {
        try {
            SkillDTO skill = skillService.getSkillById(id);
            return ResponseEntity.ok(ApiResponse.success(skill));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @PostMapping("/{id}/unlock")
    public ResponseEntity<ApiResponse<SkillDTO>> unlockSkill(@PathVariable Long id) {
        try {
            SkillDTO skill = skillService.unlockSkill(id);
            return ResponseEntity.ok(ApiResponse.success("Skill unlocked", skill));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
