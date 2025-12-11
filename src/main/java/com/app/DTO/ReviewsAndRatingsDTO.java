package com.app.DTO;

import lombok.*;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewsAndRatingsDTO {
    private Long id;
    private String username;
    private String comment;
    private Double rating;
}
 