package com.eduquest.service;

import com.eduquest.entity.NPC;
import com.eduquest.repository.NPCRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NPCService {
    
    private final NPCRepository npcRepository;
    
    public List<NPC> getAllNPCs() {
        return npcRepository.findByActiveTrue();
    }
    
    public NPC getNPCById(Long id) {
        return npcRepository.findById(id).orElse(null);
    }
    
    public List<NPC> getNPCsByWorld(Long worldId) {
        return npcRepository.findByWorldId(worldId);
    }
    
    public NPC createNPC(NPC npc) {
        return npcRepository.save(npc);
    }
    
    public NPC updateNPC(Long id, NPC npcDetails) {
        NPC npc = npcRepository.findById(id).orElse(null);
        if (npc != null) {
            npc.setName(npcDetails.getName());
            npc.setDescription(npcDetails.getDescription());
            npc.setAvatar(npcDetails.getAvatar());
            npc.setWorld(npcDetails.getWorld());
            npc.setPositionX(npcDetails.getPositionX());
            npc.setPositionY(npcDetails.getPositionY());
            npc.setDialogue(npcDetails.getDialogue());
            npc.setQuestHint(npcDetails.getQuestHint());
            return npcRepository.save(npc);
        }
        return null;
    }
    
    public void deleteNPC(Long id) {
        npcRepository.deleteById(id);
    }
}
