package com.app.DTO;
 
import lombok.Getter;

import lombok.Setter;
 
@Getter

@Setter

public class CheckoutConfirmRequest {

    private String sessionId;       // Stripe session ID

    private Long userId;            // who placed the order

    private String shippingAddress; // address for delivery

}

 