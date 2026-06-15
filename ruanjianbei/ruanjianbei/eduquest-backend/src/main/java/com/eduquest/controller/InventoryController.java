package com.eduquest.controller;

import com.eduquest.dto.ApiResponse;
import com.eduquest.dto.InventoryDTO;
import com.eduquest.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
public class InventoryController {
    
    @Autowired
    private InventoryService inventoryService;
    
    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<List<InventoryDTO>>> getUserInventory(@PathVariable Long userId) {
        List<InventoryDTO> inventory = inventoryService.getUserInventory(userId);
        return ResponseEntity.ok(ApiResponse.success(inventory));
    }
    
    @PostMapping("/{userId}")
    public ResponseEntity<ApiResponse<InventoryDTO>> addItem(
            @PathVariable Long userId,
            @RequestBody InventoryDTO itemDTO) {
        InventoryDTO item = inventoryService.addItem(userId, itemDTO);
        return ResponseEntity.ok(ApiResponse.success("Item added", item));
    }
    
    @DeleteMapping("/{itemId}")
    public ResponseEntity<ApiResponse<Void>> removeItem(@PathVariable Long itemId) {
        inventoryService.removeItem(null, itemId);
        return ResponseEntity.ok(ApiResponse.success("Item removed", null));
    }
    
    @PostMapping("/{userId}/{itemId}/equip")
    public ResponseEntity<ApiResponse<InventoryDTO>> equipItem(
            @PathVariable Long userId,
            @PathVariable Long itemId) {
        try {
            InventoryDTO item = inventoryService.equipItem(userId, itemId);
            return ResponseEntity.ok(ApiResponse.success("Item equipped", item));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @PostMapping("/{userId}/{itemId}/unequip")
    public ResponseEntity<ApiResponse<InventoryDTO>> unequipItem(
            @PathVariable Long userId,
            @PathVariable Long itemId) {
        try {
            InventoryDTO item = inventoryService.unequipItem(userId, itemId);
            return ResponseEntity.ok(ApiResponse.success("Item unequipped", item));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
