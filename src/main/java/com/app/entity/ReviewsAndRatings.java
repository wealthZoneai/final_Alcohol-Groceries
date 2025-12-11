package com.app.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewsAndRatings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;   // optional: user name who reviewed
    private String comment;
    
    @Column(nullable = false)
    private Double rating;     // e.g. 4.5

    @ManyToOne
    @JoinColumn(name = "item_id")
    private Items item;
}
