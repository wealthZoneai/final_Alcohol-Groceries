package com.app.service;

import java.util.ArrayList;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.app.DTO.CartDataDTO;
import com.app.DTO.CartItemDTO;
import com.app.DTO.ItemsDTO;
import com.app.entity.Cart;
import com.app.entity.CartItem;
import com.app.entity.Items;
import com.app.entity.User;
import com.app.repository.CartItemRepository;
import com.app.repository.CartRepository;
import com.app.repository.ItemsRepository;
import com.app.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ItemsRepository itemsRepository;
    private final UserRepository userRepository;
 
    // ---------------------------------------------------------
    // 🔥 1. ADD ITEM — NO STOCK REDUCTION
    // ---------------------------------------------------------
    public CartDataDTO addItemToCart(Long userId, Long itemId, Double quantity) {
 
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
 
        Items item = itemsRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Item not found"));
 
        validateQuantity(item, quantity);
 
        if (quantity > item.getStock()) {
            throw new RuntimeException("Only " + item.getStock() + " available");
        }
 
        Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUser(user);
                    newCart.setTotalPrice(0.0);
                    newCart.setCartItems(new ArrayList<>());
                    return cartRepository.save(newCart);
                });
 
        Optional<CartItem> existing = cart.getCartItems().stream()
                .filter(ci -> ci.getItem().getId().equals(itemId))
                .findFirst();
 
        if (existing.isPresent()) {
 
            CartItem ci = existing.get();
            double newQty = ci.getQuantity() + quantity;
 
            validateQuantity(item, newQty);
 
            if (newQty > item.getStock()) {
                throw new RuntimeException("Only " + item.getStock() + " available");
            }
 
            ci.setQuantity(newQty);
 
        } else {
 
            CartItem newItem = new CartItem();
            newItem.setCart(cart);
            newItem.setItem(item);
            newItem.setQuantity(quantity);
 
            newItem.setMinValue(item.getMinValue());
            newItem.setMaxValue(item.getMaxValue());
            newItem.setStepValue(item.getStepValue());
 
            cart.getCartItems().add(newItem);
        }
 
        recalcTotal(cart);
        return convertToDTO(cartRepository.save(cart));
    }
 
    // ---------------------------------------------------------
    // 🔥 2. UPDATE QUANTITY — NO STOCK REDUCTION
    // ---------------------------------------------------------
    public CartDataDTO updateItemQuantity(Long userId, Long itemId, Double newQty) {
 
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Cart not found"));
 
        CartItem cartItem = cart.getCartItems().stream()
                .filter(ci -> ci.getItem().getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Item not in cart"));
 
        Items item = cartItem.getItem();
 
        validateQuantity(item, newQty);
 
        if (newQty > item.getStock()) {
            throw new RuntimeException("Only " + item.getStock() + " available");
        }
 
        cartItem.setQuantity(newQty);
 
        recalcTotal(cart);
        return convertToDTO(cartRepository.save(cart));
    }
 
    // ---------------------------------------------------------
    // 🔥 3. REMOVE ITEM FROM CART — NO STOCK UPDATE
    // ---------------------------------------------------------
    public CartDataDTO removeItemFromCart(Long userId, Long itemId) {
 
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Cart not found"));
 
        CartItem removed = cart.getCartItems().stream()
                .filter(ci -> ci.getItem().getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Item not in cart"));
 
        cart.getCartItems().remove(removed);
        cartItemRepository.delete(removed);
 
        recalcTotal(cart);
        return convertToDTO(cartRepository.save(cart));
    }
 
    // ---------------------------------------------------------
    // 🔥 4. CLEAR CART — NO STOCK UPDATE
    // ---------------------------------------------------------
    public CartDataDTO clearCart(Long userId) {
 
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Cart not found"));
 
        cartItemRepository.deleteAll(cart.getCartItems());
        cart.getCartItems().clear();
        cart.setTotalPrice(0.0);
 
        return convertToDTO(cartRepository.save(cart));
    }
 
    // ---------------------------------------------------------
    // 🔥 5. GET CART
    // ---------------------------------------------------------
    public CartDataDTO getCartByUser(Long userId) {
 
        Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> cartRepository.save(
                        Cart.builder()
                                .user(userRepository.findById(userId)
                                        .orElseThrow(() -> new RuntimeException("User not found")))
                                .totalPrice(0.0)
                                .build()
                ));
 
        return convertToDTO(cart);
    }
 
    // ---------------------------------------------------------
    // 🔥 VALIDATION LOGIC
    // ---------------------------------------------------------
    private void validateQuantity(Items item, Double qty) {
 
        if (qty < item.getMinValue()) {
            throw new RuntimeException("Minimum quantity allowed: " + item.getMinValue());
        }
 
        if (qty > item.getMaxValue()) {
            throw new RuntimeException("Maximum quantity allowed: " + item.getMaxValue());
        }
 
        double diff = qty - item.getMinValue();
 
        if (diff % item.getStepValue() != 0) {
            throw new RuntimeException("Quantity must be in steps of " + item.getStepValue());
        }
    }
 
    // ---------------------------------------------------------
    // 🔥 CALCULATE TOTAL PRICE
    // ---------------------------------------------------------
    private void recalcTotal(Cart cart) {
 
        double total = cart.getCartItems().stream()
                .mapToDouble(ci -> {
                    double price = ci.getItem().getPrice();
                    double discount = Optional.ofNullable(ci.getItem().getDiscount()).orElse(0.0);
                    return (price - discount) * ci.getQuantity();
                })
                .sum();
 
        cart.setTotalPrice(total);
    }
 
    // ---------------------------------------------------------
    // 🔥 CONVERT CART TO DTO
    // ---------------------------------------------------------
    private CartDataDTO convertToDTO(Cart cart) {
 
        return CartDataDTO.builder()
                .id(cart.getId())
                .userId(cart.getUser().getId())
                .userName(cart.getUser().getUsername())
                .totalPrice(cart.getTotalPrice())
                .cartItems(
                        cart.getCartItems().stream()
                                .map(ci -> CartItemDTO.builder()
                                        .id(ci.getId())
                                        .quantity(ci.getQuantity())
                                        .minValue(ci.getMinValue())
                                        .maxValue(ci.getMaxValue())
                                        .stepValue(ci.getStepValue())
                                        .item(
                                                ItemsDTO.builder()
                                                        .id(ci.getItem().getId())
                                                        .name(ci.getItem().getName())
                                                        .price(ci.getItem().getPrice())
                                                        .discount(ci.getItem().getDiscount())
                                                        .imageUrl(ci.getItem().getImageUrl())
                                                        .description(ci.getItem().getDescription())
                                                        .unitType(ci.getItem().getUnitType())
                                                        .stock(ci.getItem().getStock())
                                                        .minValue(ci.getItem().getMinValue())
                                                        .maxValue(ci.getItem().getMaxValue())
                                                        .stepValue(ci.getItem().getStepValue())
                                                        .build()
                                        )
                                        .build()
                                ).collect(Collectors.toList())
                )
                .build();
    }
 
 }
