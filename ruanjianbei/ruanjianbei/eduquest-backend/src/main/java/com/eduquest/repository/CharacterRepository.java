package com.eduquest.repository;

import com.eduquest.entity.Character;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CharacterRepository extends JpaRepository<Character, Long> {
    
    List<Character> findByCharacterType(String characterType);
    
    List<Character> findByLevel(Integer level);
    
    List<Character> findByIsBossTrue();
    
    List<Character> findByIsBossFalse();
}
