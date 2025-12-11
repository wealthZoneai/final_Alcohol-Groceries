package com.app.DTO;

import java.util.ArrayList;
import java.util.List;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartDataDTO {
    private Long id;
    private Long userId;
    private String userName;   // <-- Fix type
    private Double totalPrice;
    @Builder.Default
    private List<CartItemDTO> cartItems = new ArrayList<>();
}
