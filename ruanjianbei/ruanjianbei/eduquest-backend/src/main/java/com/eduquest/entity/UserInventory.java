package com.eduquest.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "user_inventory")
public class UserInventory {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @Column(name = "item_id")
    private Long itemId;
    
    @Column(name = "item_name", nullable = false)
    private String itemName;
    
    @Column(name = "item_type")
    private String itemType = "EQUIPMENT"; // EQUIPMENT, CONSUMABLE, MATERIAL
    
    @Column(name = "rarity")
    private String rarity = "COMMON"; // COMMON, UNCOMMON, RARE, EPIC, LEGENDARY
    
    @Column(name = "quantity")
    private Integer quantity = 1;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "effect_value")
    private Integer effectValue = 0;
    
    @Column(name = "price")
    private Integer price = 0;
    
    @Column(name = "image_url")
    private String imageUrl;
    
    @Column(name = "is_equipped")
    private Boolean isEquipped = false;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
