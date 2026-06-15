package com.eduquest.repository;

import com.eduquest.entity.Equipment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EquipmentRepository extends JpaRepository<Equipment, Long> {
    List<Equipment> findByActiveTrue();
    List<Equipment> findByType(String type);
    List<Equipment> findByLevelRequirementLessThanEqual(Integer level);
}
