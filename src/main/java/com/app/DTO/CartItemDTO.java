package com.app.DTO;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartItemDTO {
    private Long id;
    private Double quantity;
    private ItemsDTO item;  // simplified for frontend
    
    private Double minValue;
    private Double maxValue;
    private Double stepValue;
 
}
