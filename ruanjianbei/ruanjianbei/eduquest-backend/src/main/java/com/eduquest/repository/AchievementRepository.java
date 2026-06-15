package com.eduquest.repository;

import com.eduquest.entity.Achievement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AchievementRepository extends JpaRepository<Achievement, Long> {
    List<Achievement> findByActiveTrue();
    List<Achievement> findByType(String type);
}
