package com.eduquest.service;

import com.eduquest.dto.InventoryDTO;
import com.eduquest.entity.UserInventory;
import com.eduquest.repository.UserInventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventoryService {
    
    @Autowired
    private UserInventoryRepository inventoryRepository;
    
    public List<InventoryDTO> getUserInventory(Long userId) {
        return inventoryRepository.findByUserId(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public InventoryDTO addItem(Long userId, InventoryDTO itemDTO) {
        UserInventory item = new UserInventory();
        item.setUserId(userId);
        item.setItemId(itemDTO.getItemId());
        item.setItemName(itemDTO.getItemName());
        item.setItemType(itemDTO.getItemType());
        item.setRarity(itemDTO.getRarity());
        item.setQuantity(itemDTO.getQuantity());
        item.setDescription(itemDTO.getDescription());
        item.setEffectValue(itemDTO.getEffectValue());
        item.setPrice(itemDTO.getPrice());
        item.setImageUrl(itemDTO.getImageUrl());
        
        item = inventoryRepository.save(item);
        return convertToDTO(item);
    }
    
    public void removeItem(Long userId, Long itemId) {
        inventoryRepository.deleteById(itemId);
    }
    
    public InventoryDTO equipItem(Long userId, Long itemId) {
        UserInventory item = inventoryRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Item not found"));
        
        item.setIsEquipped(true);
        item = inventoryRepository.save(item);
        return convertToDTO(item);
    }
    
    public InventoryDTO unequipItem(Long userId, Long itemId) {
        UserInventory item = inventoryRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Item not found"));
        
        item.setIsEquipped(false);
        item = inventoryRepository.save(item);
        return convertToDTO(item);
    }
    
    private InventoryDTO convertToDTO(UserInventory item) {
        InventoryDTO dto = new InventoryDTO();
        dto.setId(item.getId());
        dto.setItemId(item.getItemId());
        dto.setItemName(item.getItemName());
        dto.setItemType(item.getItemType());
        dto.setRarity(item.getRarity());
        dto.setQuantity(item.getQuantity());
        dto.setDescription(item.getDescription());
        dto.setEffectValue(item.getEffectValue());
        dto.setPrice(item.getPrice());
        dto.setImageUrl(item.getImageUrl());
        dto.setIsEquipped(item.getIsEquipped());
        return dto;
    }
}
