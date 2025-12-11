package com.app.DTO;

import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubCategoryDTO {
    private Long id;
    private String name;
    private String imageUrl;
    private String description;
    private Boolean status;
    private List<ItemsDTO> items;
}
