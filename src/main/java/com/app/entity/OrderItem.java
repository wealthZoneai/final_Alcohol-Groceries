package com.app.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
 
import jakarta.persistence.*;
 
import lombok.*;

@Entity
 
@Getter
 
@Setter
 
@NoArgsConstructor
 
@AllArgsConstructor
 
@Builder
 
public class OrderItem {

    @Id
 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
 
    private Long id;

    private Double quantity;
 
    private Double priceAtPurchase;
 
    private Double discountAtPurchase;

    @ManyToOne
 
    @JoinColumn(name = "order_id")
 
    @JsonBackReference
 
    private Order order;

    // Show item details inside order output JSON
 
    @ManyToOne
 
    @JoinColumn(name = "item_id")
 
    private Items item;
 
}
 
 
 