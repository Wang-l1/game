package com.eduquest.service;

import com.eduquest.dto.WorldDTO;
import com.eduquest.entity.World;
import com.eduquest.repository.WorldRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WorldService {
    
    @Autowired
    private WorldRepository worldRepository;
    
    public List<WorldDTO> getAllWorlds() {
        return worldRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<WorldDTO> getUnlockedWorlds() {
        return worldRepository.findByIsUnlockedTrue().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public WorldDTO getWorldById(Long id) {
        World world = worldRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("World not found"));
        return convertToDTO(world);
    }
    
    public WorldDTO createWorld(WorldDTO worldDTO) {
        World world = convertToEntity(worldDTO);
        world = worldRepository.save(world);
        return convertToDTO(world);
    }
    
    public WorldDTO updateWorld(Long id, WorldDTO worldDTO) {
        World world = worldRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("World not found"));
        
        world.setName(worldDTO.getName());
        world.setDescription(worldDTO.getDescription());
        world.setImageUrl(worldDTO.getImageUrl());
        world.setRequiredLevel(worldDTO.getRequiredLevel());
        world.setDifficulty(worldDTO.getDifficulty());
        
        world = worldRepository.save(world);
        return convertToDTO(world);
    }
    
    public void deleteWorld(Long id) {
        worldRepository.deleteById(id);
    }
    
    private WorldDTO convertToDTO(World world) {
        WorldDTO dto = new WorldDTO();
        dto.setId(world.getId());
        dto.setName(world.getName());
        dto.setDescription(world.getDescription());
        dto.setImageUrl(world.getImageUrl());
        dto.setRequiredLevel(world.getRequiredLevel());
        dto.setWorldOrder(world.getWorldOrder());
        dto.setTotalTasks(world.getTotalTasks());
        dto.setCompletedTasks(world.getCompletedTasks());
        dto.setIsUnlocked(world.getIsUnlocked());
        dto.setDifficulty(world.getDifficulty());
        dto.setRewardExperience(world.getRewardExperience());
        dto.setRewardGold(world.getRewardGold());
        return dto;
    }
    
    private World convertToEntity(WorldDTO dto) {
        World world = new World();
        world.setName(dto.getName());
        world.setDescription(dto.getDescription());
        world.setImageUrl(dto.getImageUrl());
        world.setRequiredLevel(dto.getRequiredLevel());
        world.setWorldOrder(dto.getWorldOrder());
        world.setTotalTasks(dto.getTotalTasks());
        world.setCompletedTasks(dto.getCompletedTasks());
        world.setIsUnlocked(dto.getIsUnlocked());
        world.setDifficulty(dto.getDifficulty());
        world.setRewardExperience(dto.getRewardExperience());
        world.setRewardGold(dto.getRewardGold());
        return world;
    }
}
