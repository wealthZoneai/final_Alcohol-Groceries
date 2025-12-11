package com.app.entity;

import java.util.ArrayList;
 
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
 
import jakarta.persistence.*;
 
import lombok.*;

@Entity
 
@Getter
 
@Setter
 
@NoArgsConstructor
 
@AllArgsConstructor
 
@Builder
 
public class Items {

    @Id
 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
 
    private Long id;

    private String name;
 
    private Double price;
 
    private Double discount;
 
    private Double rating;

   private Boolean isFavorite;
 
    private String imageUrl;

    @Column(length = 1000)
 
    private String description;

    // ❌ Prevent recursion: Item → SubCategory → Category → SubCategory → ...
 
    @ManyToOne
 
    @JoinColumn(name = "sub_category_id")
 
    @JsonIgnore
 
    private SubCategory subCategory;

    
 
    @JsonIgnore
 
    @OneToMany(mappedBy = "item", cascade = CascadeType.ALL, orphanRemoval = true)
 
    private List<ReviewsAndRatings> reviews = new ArrayList<>();

// 📌 New weight/measurement system

    @Enumerated(EnumType.STRING)

    private UnitType unitType;  // KILOGRAM, GRAM, LITRE, MILLILITRE, BOTTLE, PIECE, PACK, BOX
 
    private Double minValue;

    private Double maxValue;

    private Double stepValue;

    private Double stock;
    
    @ManyToMany
    @JoinTable(
            name = "favorite_items_mapping",
            joinColumns = @JoinColumn(name = "item_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    @JsonIgnore
    private List<User> favoriteUsers = new ArrayList<>();
 
 
}
 
 