package com.app.entity;
 
import lombok.Data;
 
@Data
public class CheckoutConfirmRequest {
    private Long userId;
    private String sessionId;
    private String shippingAddress;
}
 
 