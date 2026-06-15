package com.eduquest.controller;

import com.eduquest.dto.ApiResponse;
import com.eduquest.entity.Equipment;
import com.eduquest.service.EquipmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/equipment")
@RequiredArgsConstructor
public class EquipmentController {
    
    private final EquipmentService equipmentService;
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<Equipment>>> getAllEquipment() {
        return ResponseEntity.ok(ApiResponse.success(equipmentService.getAllEquipment()));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Equipment>> getEquipmentById(@PathVariable Long id) {
        Equipment equipment = equipmentService.getEquipmentById(id);
        if (equipment != null) {
            return ResponseEntity.ok(ApiResponse.success(equipment));
        }
        return ResponseEntity.notFound().build();
    }
    
    @GetMapping("/type/{type}")
    public ResponseEntity<ApiResponse<List<Equipment>>> getEquipmentByType(@PathVariable String type) {
        return ResponseEntity.ok(ApiResponse.success(equipmentService.getEquipmentByType(type)));
    }
    
    @GetMapping("/level/{level}")
    public ResponseEntity<ApiResponse<List<Equipment>>> getEquipmentByLevel(@PathVariable Integer level) {
        return ResponseEntity.ok(ApiResponse.success(equipmentService.getEquipmentByLevel(level)));
    }
    
    @PostMapping
    public ResponseEntity<ApiResponse<Equipment>> createEquipment(@RequestBody Equipment equipment) {
        return ResponseEntity.ok(ApiResponse.success(equipmentService.createEquipment(equipment)));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Equipment>> updateEquipment(@PathVariable Long id, @RequestBody Equipment equipment) {
        Equipment updated = equipmentService.updateEquipment(id, equipment);
        if (updated != null) {
            return ResponseEntity.ok(ApiResponse.success(updated));
        }
        return ResponseEntity.notFound().build();
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteEquipment(@PathVariable Long id) {
        equipmentService.deleteEquipment(id);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}
