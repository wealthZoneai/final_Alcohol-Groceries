package com.app.DTO;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductDTO {
    private Long id;
    private String description;

    private Long itemId;
    private String name;
    private String imageUrl;
    private Double price;
    private Double rating;
}

