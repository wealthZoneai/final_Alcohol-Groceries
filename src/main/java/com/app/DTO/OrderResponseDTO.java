package com.app.DTO;
 
import java.time.LocalDateTime;
 
import lombok.Data;
 
@Data
 
public class OrderResponseDTO {
 
    private Long orderId;
 
    private double totalAmount;
 
    private String status;
 
    private LocalDateTime orderDate;
 
}
 
 
 
 