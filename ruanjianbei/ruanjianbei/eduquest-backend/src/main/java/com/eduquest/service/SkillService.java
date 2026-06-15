package com.eduquest.service;

import com.eduquest.dto.SkillDTO;
import com.eduquest.entity.Skill;
import com.eduquest.repository.SkillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SkillService {
    
    @Autowired
    private SkillRepository skillRepository;
    
    public List<SkillDTO> getAllSkills() {
        return skillRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<SkillDTO> getSkillsByBranch(String branch) {
        return skillRepository.findBySkillTreeBranch(branch).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public SkillDTO getSkillById(Long id) {
        Skill skill = skillRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Skill not found"));
        return convertToDTO(skill);
    }
    
    public SkillDTO unlockSkill(Long skillId) {
        Skill skill = skillRepository.findById(skillId)
                .orElseThrow(() -> new RuntimeException("Skill not found"));
        
        skill.setIsUnlocked(true);
        skill = skillRepository.save(skill);
        return convertToDTO(skill);
    }
    
    private SkillDTO convertToDTO(Skill skill) {
        SkillDTO dto = new SkillDTO();
        dto.setId(skill.getId());
        dto.setName(skill.getName());
        dto.setDescription(skill.getDescription());
        dto.setSkillType(skill.getSkillType());
        dto.setImageUrl(skill.getImageUrl());
        dto.setManaCost(skill.getManaCost());
        dto.setDamage(skill.getDamage());
        dto.setHealing(skill.getHealing());
        dto.setCooldown(skill.getCooldown());
        dto.setRequiredLevel(skill.getRequiredLevel());
        dto.setSkillPointsCost(skill.getSkillPointsCost());
        dto.setIsUnlocked(skill.getIsUnlocked());
        dto.setSkillTreeBranch(skill.getSkillTreeBranch());
        return dto;
    }
}
