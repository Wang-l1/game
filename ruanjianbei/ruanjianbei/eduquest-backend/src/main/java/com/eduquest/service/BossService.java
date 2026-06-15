package com.eduquest.service;

import com.eduquest.entity.Boss;
import com.eduquest.repository.BossRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BossService {
    
    private final BossRepository bossRepository;
    
    public List<Boss> getAllBosses() {
        return bossRepository.findByActiveTrue();
    }
    
    public Boss getBossById(Long id) {
        return bossRepository.findById(id).orElse(null);
    }
    
    public List<Boss> getBossesByWorld(Long worldId) {
        return bossRepository.findByWorldId(worldId);
    }
    
    public List<Boss> getBossesByLevel(Integer level) {
        return bossRepository.findByLevelLessThanEqual(level);
    }
    
    public Boss createBoss(Boss boss) {
        return bossRepository.save(boss);
    }
    
    public Boss updateBoss(Long id, Boss bossDetails) {
        Boss boss = bossRepository.findById(id).orElse(null);
        if (boss != null) {
            boss.setName(bossDetails.getName());
            boss.setDescription(bossDetails.getDescription());
            boss.setAvatar(bossDetails.getAvatar());
            boss.setWorld(bossDetails.getWorld());
            boss.setMaxHealth(bossDetails.getMaxHealth());
            boss.setAttack(bossDetails.getAttack());
            boss.setDefense(bossDetails.getDefense());
            boss.setLevel(bossDetails.getLevel());
            boss.setRewardExp(bossDetails.getRewardExp());
            boss.setRewardGold(bossDetails.getRewardGold());
            boss.setRewardItemId(bossDetails.getRewardItemId());
            boss.setSkills(bossDetails.getSkills());
            return bossRepository.save(boss);
        }
        return null;
    }
    
    public void deleteBoss(Long id) {
        bossRepository.deleteById(id);
    }
}
