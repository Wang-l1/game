package com.eduquest.service;

import com.eduquest.entity.Equipment;
import com.eduquest.repository.EquipmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EquipmentService {
    
    private final EquipmentRepository equipmentRepository;
    
    public List<Equipment> getAllEquipment() {
        return equipmentRepository.findByActiveTrue();
    }
    
    public Equipment getEquipmentById(Long id) {
        return equipmentRepository.findById(id).orElse(null);
    }
    
    public List<Equipment> getEquipmentByType(String type) {
        return equipmentRepository.findByType(type);
    }
    
    public List<Equipment> getEquipmentByLevel(Integer level) {
        return equipmentRepository.findByLevelRequirementLessThanEqual(level);
    }
    
    public Equipment createEquipment(Equipment equipment) {
        return equipmentRepository.save(equipment);
    }
    
    public Equipment updateEquipment(Long id, Equipment equipmentDetails) {
        Equipment equipment = equipmentRepository.findById(id).orElse(null);
        if (equipment != null) {
            equipment.setName(equipmentDetails.getName());
            equipment.setDescription(equipmentDetails.getDescription());
            equipment.setIcon(equipmentDetails.getIcon());
            equipment.setType(equipmentDetails.getType());
            equipment.setLevelRequirement(equipmentDetails.getLevelRequirement());
            equipment.setAttackBonus(equipmentDetails.getAttackBonus());
            equipment.setDefenseBonus(equipmentDetails.getDefenseBonus());
            equipment.setHealthBonus(equipmentDetails.getHealthBonus());
            equipment.setSpeedBonus(equipmentDetails.getSpeedBonus());
            equipment.setPrice(equipmentDetails.getPrice());
            return equipmentRepository.save(equipment);
        }
        return null;
    }
    
    public void deleteEquipment(Long id) {
        equipmentRepository.deleteById(id);
    }
}
