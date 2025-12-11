package com.app.entity;
 
import jakarta.persistence.*;

import lombok.*;

import java.util.List;
 
@Entity

@Getter

@Setter

@NoArgsConstructor

@AllArgsConstructor

@Builder

public class Category {
 
	

    @Id

    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long id;
 
    private String name; // Alcohol, Groceries

    private String image;

    private String description;

    private Boolean status;
 
    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL)

    private List<SubCategory> subCategories;

}

 