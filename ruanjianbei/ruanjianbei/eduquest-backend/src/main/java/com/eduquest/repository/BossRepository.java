package com.eduquest.repository;

import com.eduquest.entity.Boss;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BossRepository extends JpaRepository<Boss, Long> {
    List<Boss> findByActiveTrue();
    List<Boss> findByWorldId(Long worldId);
    List<Boss> findByLevelLessThanEqual(Integer level);
}
