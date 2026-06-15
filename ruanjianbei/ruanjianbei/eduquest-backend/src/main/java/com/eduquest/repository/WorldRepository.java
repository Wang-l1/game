package com.eduquest.repository;

import com.eduquest.entity.World;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface WorldRepository extends JpaRepository<World, Long> {
    
    List<World> findByIsUnlockedTrue();
    
    List<World> findByRequiredLevelLessThanEqual(Integer level);
    
    List<World> findByDifficulty(String difficulty);
    
    List<World> findByWorldOrder(Integer worldOrder);
}
