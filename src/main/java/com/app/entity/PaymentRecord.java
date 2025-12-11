package com.app.entity;
 
import java.time.LocalDateTime;
 
import jakarta.persistence.*;

import lombok.*;
 
@Entity

@Getter

@Setter

@NoArgsConstructor

@AllArgsConstructor

@Builder

public class PaymentRecord {
 
    @Id

    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long id;
 
    private String orderId;       // ORD-XXXX

    private Long userId;
 
    private String sessionId;     // Stripe checkout session

    private String paymentIntent; // Stripe payment intent ID

    private Long amount;          // total amount in paisa

    private String status;        // PENDING, SUCCESS, FAILED
 
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
 
    // Link DB Order ID after payment succeeds

    private Long orderRefId;

}

 