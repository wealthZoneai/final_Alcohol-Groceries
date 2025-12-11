package com.app.DTO;

import com.app.entity.UnitType;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder 
public class ItemsDTO {
    private Long id;
    private String name;
    private Double price;
    private Double discount;
    private Double rating;
    private Boolean isFavorite;
    private String imageUrl;
    private String description;
    
    private UnitType unitType;
    
    private Double minValue;
    private Double maxValue;
    private Double stepValue;
    
    private Double stock;
    
    
 
}
