package com.app.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.app.entity.Cart;
import com.app.entity.CartItem;
import com.app.entity.Order;
import com.app.entity.Order.OrderStatus;
import com.app.entity.OrderItem;
import com.app.entity.User;
import com.app.repository.CartRepository;
import com.app.repository.OrderRepository;
import com.app.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

//    @Transactional
//    public Order placeOrder(Long userId, String paymentMethod, String shippingAddress) {
//        User user = userRepository.findById(userId)
//                .orElseThrow(() -> new RuntimeException("User not found"));
//
//        Cart cart = cartRepository.findByUserId(userId)
//                .orElseThrow(() -> new RuntimeException("Cart not found"));
//
//        if (cart.getCartItems().isEmpty()) {
//            throw new RuntimeException("Cart is empty!");
//        }
//
//        Order order = new Order();
//        order.setUser(user);
//        order.setOrderDate(LocalDateTime.now());
//        order.setStatus("PENDING");
//        order.setPaymentMethod(paymentMethod);
//        order.setShippingAddress(shippingAddress);
//
//        double total = 0.0;
//
//        for (CartItem cartItem : cart.getCartItems()) {
//            OrderItem orderItem = new OrderItem();
//            orderItem.setOrder(order);
//            orderItem.setItem(cartItem.getItem());
//            orderItem.setQuantity(cartItem.getQuantity());
//            orderItem.setPriceAtPurchase(cartItem.getItem().getPrice());
//            orderItem.setDiscountAtPurchase(cartItem.getItem().getDiscount());
//
//            order.getOrderItems().add(orderItem);
//            total += orderItem.getPriceAtPurchase() * cartItem.getQuantity();
//        }
//
//        order.setTotalAmount(total);
//        orderRepository.save(order);
//        
//
//     
//
//        // clear the cart
//        cart.getCartItems().clear();
//        cart.setTotalPrice(0.0);
//        cartRepository.save(cart);
//
//        return order;
//    }
    @Transactional
    public Order placeOrder(Long userId, String paymentMethod, String shippingAddress) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        if (cart.getCartItems().isEmpty()) {
            throw new RuntimeException("Cart is empty!");
        }

        // FIX: initialize the list manually (MOST IMPORTANT FIX)
        Order order = new Order();
        order.setOrderItems(new ArrayList<>());

        order.setUser(user);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(OrderStatus.PLACED);
        order.setPaymentMethod(paymentMethod);
        order.setShippingAddress(shippingAddress);

        double total = 0.0;

        for (CartItem cartItem : cart.getCartItems()) {

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);                       // parent set
            orderItem.setItem(cartItem.getItem());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPriceAtPurchase(cartItem.getItem().getPrice());
            orderItem.setDiscountAtPurchase(cartItem.getItem().getDiscount());

            order.getOrderItems().add(orderItem);           // child added
            total += orderItem.getPriceAtPurchase() * cartItem.getQuantity();
        }

        order.setTotalAmount(total);

        // cascading will save OrderItems also
        Order savedOrder = orderRepository.save(order);

        // clear cart
        cart.getCartItems().clear();
        cart.setTotalPrice(0.0);
        cartRepository.save(cart);

        return savedOrder;
    }
    
    private static final Map<OrderStatus, OrderStatus> nextStep = Map.of(
            OrderStatus.PLACED, OrderStatus.PREPARING,
            OrderStatus.PREPARING, OrderStatus.READY,
            OrderStatus.READY, OrderStatus.ASSIGNED,
            OrderStatus.ASSIGNED, OrderStatus.PICKUP,
            OrderStatus.PICKUP, OrderStatus.OUT_FOR_DELIVERY,
            OrderStatus.OUT_FOR_DELIVERY, OrderStatus.DELIVERED
    );
 
    // ✅ ADD THIS HERE
    private boolean isValidTransition(OrderStatus current, OrderStatus next) {
        return nextStep.get(current) == next;
    }
 
    
    public Order updateOrderStatus(Long orderId, OrderStatus newStatus) {
 
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with ID " + orderId));
 
        OrderStatus current = order.getStatus();
 
        // ✨ Validation: Prevent invalid jumps (ex: PLACED → PICKUP directly)
        if (!isValidTransition(current, newStatus)) {
            throw new RuntimeException("Invalid status update: " + current + " → " + newStatus);
        }
 
        order.setStatus(newStatus);
        return orderRepository.save(order);
    }
    // ===========================================================
    // ✅ GET ORDERS BY STATUS
    // ===========================================================
    public List<Order> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatusOrderByOrderDateDesc(status);
    }
 
 

}
