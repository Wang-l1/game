package com.eduquest.repository;

import com.eduquest.entity.NPC;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NPCRepository extends JpaRepository<NPC, Long> {
    List<NPC> findByActiveTrue();
    List<NPC> findByWorldId(Long worldId);
}
