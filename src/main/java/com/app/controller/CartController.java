package com.app.controller;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.app.DTO.CartDataDTO;
import com.app.service.CartService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/Cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    // ================== Add Item to Cart ============================
    
    @PostMapping("/addToCart")
    public CartDataDTO addItem(
            @RequestParam Long userId,
            @RequestParam Long itemId,
            @RequestParam(defaultValue = "1") Double quantity
    ) {
        return cartService.addItemToCart(userId, itemId, quantity);
    }

    //================== Get Cart===========================
    
    @GetMapping("/getCartByUserId")
    public CartDataDTO getCart(@RequestParam Long userId) {
        return cartService.getCartByUser(userId);
    }

    //=============== Update Quantity=======================
    
    @PutMapping("/updateQuantity")
    public CartDataDTO updateQuantity(
            @RequestParam Long userId,
            @RequestParam Long itemId,
            @RequestParam Double quantity
    ) {
        return cartService.updateItemQuantity(userId, itemId, quantity);
    }

    //==================== Remove Item======================
    
    @DeleteMapping("/removeItemFromCart")
    public CartDataDTO removeItem(
            @RequestParam Long userId,
            @RequestParam Long itemId
    ) {
        return cartService.removeItemFromCart(userId, itemId);
    }

    //================ Clear Cart=====================
    
    @DeleteMapping("/clearCart")
    public String clearCart(@RequestParam Long userId) {
        cartService.clearCart(userId);
        return "Cart cleared successfully";
    }
}
