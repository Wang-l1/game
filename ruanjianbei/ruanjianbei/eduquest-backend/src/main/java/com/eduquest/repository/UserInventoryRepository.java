package com.eduquest.repository;

import com.eduquest.entity.UserInventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserInventoryRepository extends JpaRepository<UserInventory, Long> {
    
    List<UserInventory> findByUserId(Long userId);
    
    List<UserInventory> findByUserIdAndItemType(Long userId, String itemType);
    
    Optional<UserInventory> findByUserIdAndItemId(Long userId, Long itemId);
    
    List<UserInventory> findByUserIdAndIsEquipped(Long userId, Boolean isEquipped);
}
