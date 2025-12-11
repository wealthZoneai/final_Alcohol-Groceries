package com.app.controller;
 
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
 
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
 
import com.app.DTO.CartDataDTO;
import com.app.DTO.CartItemDTO;
import com.app.DTO.OrderResponseDTO;
import com.app.DTO.CheckoutRequest;
import com.app.DTO.CheckoutConfirmRequest;
 
import com.app.entity.Items;
import com.app.entity.Order;
import com.app.entity.OrderItem;
import com.app.entity.Order.OrderStatus;
import com.app.repository.ItemsRepository;
import com.app.repository.OrderRepository;
import com.app.repository.UserRepository;
 
import com.app.service.CartService;
import com.app.service.PaymentService;
import com.app.service.EmailService;
 
import lombok.RequiredArgsConstructor;
 
// Stripe imports
import com.stripe.Stripe;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
 
@RestController
@RequestMapping("/api/checkout")
@RequiredArgsConstructor
public class CheckoutController {
 
    @Value("${stripe.secret.key}")
    private String stripeSecretKey;
 
    private final CartService cartService;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ItemsRepository itemsRepository;
    private final PaymentService paymentService;
    private final EmailService emailService;
 
    // 1️⃣ CREATE CHECKOUT SESSION
    @PostMapping("/create-checkout-session")
    public ResponseEntity<?> createCheckoutSession(@RequestBody CheckoutRequest request) throws Exception {
 
        Stripe.apiKey = stripeSecretKey;
 
        CartDataDTO cart = cartService.getCartByUser(request.getUserId());
        if (cart.getCartItems().isEmpty()) {
            return ResponseEntity.badRequest().body("Cart is empty");
        }
 
        String orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        long totalAmount = Math.round(cart.getTotalPrice() * 100);
 
        List<SessionCreateParams.LineItem> lineItems = new ArrayList<>();
 
        for (CartItemDTO item : cart.getCartItems()) {
            long price = Math.round(item.getItem().getPrice() * 100);
 
            lineItems.add(
                    SessionCreateParams.LineItem.builder()
                            .setQuantity(item.getQuantity().longValue())
                            .setPriceData(
                                    SessionCreateParams.LineItem.PriceData.builder()
                                            .setCurrency("inr")
                                            .setUnitAmount(price)
                                            .setProductData(
                                                    SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                            .setName(item.getItem().getName())
                                                            .build()
                                            ).build()
                            ).build()
            );
        }
 
        SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(request.getSuccessUrl() + "?session_id={CHECKOUT_SESSION_ID}")
                .setCancelUrl(request.getCancelUrl())
                .addAllLineItem(lineItems)
                .build();
 
        Session session = Session.create(params);
 
        paymentService.createPendingPayment(orderId, request.getUserId(), totalAmount, session.getId());
 
        return ResponseEntity.ok(
                Map.of(
                        "checkoutUrl", session.getUrl(),
                        "orderId", orderId,
                        "sessionId", session.getId()
                )
        );
    }
 
    // 2️⃣ CHECK PAYMENT STATUS
    @GetMapping("/session-status")
    public ResponseEntity<String> getSessionStatus(@RequestParam String sessionId) {
        try {
            Stripe.apiKey = stripeSecretKey;
            Session session = Session.retrieve(sessionId);
            return ResponseEntity.ok(session.getPaymentStatus());
        } catch (Exception e) {
            return ResponseEntity.ok("error");
        }
    }
 
    // 3️⃣ CONFIRM ORDER + SEND EMAIL HERE
    @PostMapping("/confirm-order")
    public ResponseEntity<?> confirmOrder(@RequestBody CheckoutConfirmRequest req) {
 
        try {
            Stripe.apiKey = stripeSecretKey;
            Session session = Session.retrieve(req.getSessionId());
 
            if (!"paid".equalsIgnoreCase(session.getPaymentStatus())) {
                return ResponseEntity.badRequest().body("Payment not completed");
            }
 
            CartDataDTO cart = cartService.getCartByUser(req.getUserId());
            if (cart.getCartItems().isEmpty()) {
                return ResponseEntity.badRequest().body("Cart is empty");
            }
 
            // Create Order
            Order order = new Order();
            order.setUser(userRepository.findById(req.getUserId()).orElseThrow());
            order.setOrderDate(LocalDateTime.now());
            order.setStatus(OrderStatus.PLACED);
            order.setTotalAmount(cart.getTotalPrice());
            order.setPaymentMethod("Stripe");
            order.setShippingAddress(req.getShippingAddress());
 
            List<OrderItem> orderItems = new ArrayList<>();
 
            for (CartItemDTO cartItem : cart.getCartItems()) {
                Items item = itemsRepository.findById(cartItem.getItem().getId())
                        .orElseThrow(() -> new RuntimeException("Item not found"));
 
                OrderItem oi = new OrderItem();
                oi.setOrder(order);
                oi.setItem(item);
                oi.setQuantity(cartItem.getQuantity());
                oi.setPriceAtPurchase(item.getPrice());
                oi.setDiscountAtPurchase(item.getDiscount());
 
                orderItems.add(oi);
            }
 
            order.setOrderItems(orderItems);
            Order savedOrder = orderRepository.save(order);
 
            // Mark Payment SUCCESS
            paymentService.markSuccess(req.getSessionId(), session.getPaymentIntent(), savedOrder.getId());
 
            // Clear Cart
            cartService.clearCart(req.getUserId());
 
            // -------------- SEND ORDER CONFIRMATION EMAIL ----------------
            try {
                System.out.println("📧 Sending order confirmation email...");
                emailService.sendOrderConfirmationEmail(
                        savedOrder.getUser().getEmail(),
                        savedOrder.getUser().getUsername(),
                        savedOrder.getId(),
                        savedOrder.getTotalAmount(),
                        savedOrder.getPaymentMethod(),
                        savedOrder.getShippingAddress()
                );
                System.out.println("✅ Email sent successfully!");
            } catch (Exception e) {
                System.out.println("❌ Email sending failed: " + e.getMessage());
            }
            // -----------------------------------------------------------------
 
            // RESPONSE DTO
            OrderResponseDTO response = new OrderResponseDTO();
            response.setOrderId(savedOrder.getId());
            response.setTotalAmount(savedOrder.getTotalAmount());
      //      response.setStatus(orderSt.getStatus());
            response.setOrderDate(savedOrder.getOrderDate());
 
            return ResponseEntity.ok(response);
 
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Order creation failed");
        }
    }
 
//    // Get latest order
//    @GetMapping("/currentorder/{userId}")
//    public ResponseEntity<?> getCurrentOrder(@PathVariable Long userId) {
//        Order latestOrder = orderRepository.findTopByUserIdOrderByOrderDateDesc(userId);
//        if (latestOrder == null) {
//            return ResponseEntity.ok("No orders found for user");
//        }
//        return ResponseEntity.ok(latestOrder);
//    }
// 
//    // Get all orders
//    @GetMapping("/allorders/{userId}")
//    public ResponseEntity<?> getAllOrders(@PathVariable Long userId) {
//        return ResponseEntity.ok(orderRepository.findByUserIdOrderByOrderDateDesc(userId));
//    }
    
    
}
 
 