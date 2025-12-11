package com.app.entity;
 
import jakarta.persistence.*;

import lombok.*;
 
@Entity

@Getter

@Setter

@NoArgsConstructor

@AllArgsConstructor

@Builder

public class CartItem {
 
    @Id

    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long id;
 
    private Double quantity;
 
    @ManyToOne

    @JoinColumn(name = "cart_id")

    private Cart cart;
 
    @ManyToOne

    @JoinColumn(name = "item_id")

    private Items item;

    // 🔥 Add these fields

    private Double minValue;

    private Double maxValue;

    private Double stepValue;
 
    public Double getSubtotal() {

        double effectivePrice = item.getPrice();

        if (item.getDiscount() != null && item.getDiscount() > 0) {

            effectivePrice -= item.getDiscount();

        }

        return effectivePrice * quantity;

    }

}

 