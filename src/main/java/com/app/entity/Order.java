package com.app.entity;

import java.time.LocalDateTime;
 
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
 
import com.fasterxml.jackson.annotation.JsonManagedReference;
 
import jakarta.persistence.*;
 
import lombok.*;

@Entity
 
@Table(name = "orders") // order = SQL reserved word, so rename
 
@Getter
 
@Setter
 
@NoArgsConstructor
 
@AllArgsConstructor
 
@Builder
 
public class Order {

    @Id
 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
 
    private Long id;

    private LocalDateTime orderDate;

   

    private Double totalAmount;

    private String paymentMethod;

    private String shippingAddress;

    // ❌ Do not return user info
 
    @ManyToOne
 
    @JoinColumn(name = "user_id")
 
    @JsonIgnore
 
    private User user;

    // ✅ Include order items
 
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
 
    @JsonManagedReference
 
    private List<OrderItem> orderItems;
 
    @Enumerated(EnumType.STRING)   // ✅ Store enum as string in DB
    private OrderStatus status;


public enum OrderStatus {
   PAID,
    PLACED,
    PREPARING,
    READY,
    ASSIGNED,
    PICKUP,
    OUT_FOR_DELIVERY,
    DELIVERED
}
}
 
 
 
 