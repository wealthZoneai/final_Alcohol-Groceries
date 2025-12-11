package com.app.DTO;

import java.util.List;

import lombok.Data;

@Data
public class CheckoutRequest {
  //  private List<CartDataDTO> items;
	 private Long userId;
    private String successUrl;
    private String cancelUrl;
}