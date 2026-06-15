package com.eduquest.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventoryDTO {
    private Long id;
    private Long itemId;
    private String itemName;
    private String itemType;
    private String rarity;
    private Integer quantity;
    private String description;
    private Integer effectValue;
    private Integer price;
    private String imageUrl;
    private Boolean isEquipped;
}
