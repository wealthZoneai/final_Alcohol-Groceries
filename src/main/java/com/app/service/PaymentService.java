package com.app.service;
 
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.app.entity.Items;
import com.app.entity.Order;
import com.app.entity.OrderItem;
import com.app.entity.PaymentRecord;
import com.app.repository.ItemsRepository;
import com.app.repository.OrderItemRepository;
import com.app.repository.OrderRepository;
import com.app.repository.PaymentRecordRepository;

import lombok.RequiredArgsConstructor;
 
/* ============================================

      PAYMENT SERVICE INTERFACE

   ============================================ */

public interface PaymentService {
 
    PaymentRecord createPendingPayment(String orderId, Long userId, Long amount, String sessionId);
 
    PaymentRecord markSuccess(String sessionId, String paymentIntent, Long orderRefId);
 
    PaymentRecord getByOrderId(String orderId);

}
 
/* ============================================

      PAYMENT SERVICE IMPLEMENTATION

   ============================================ */

@Service
@RequiredArgsConstructor
@Transactional
class PaymentServiceImpl implements PaymentService {
 
    private final PaymentRecordRepository repo;
    private final OrderRepository orderRepo;
    private final OrderItemRepository orderItemRepo;
    private final ItemsRepository itemsRepo;
 
    @Override
    public PaymentRecord createPendingPayment(String orderId, Long userId, Long amount, String sessionId) {
 
        PaymentRecord p = PaymentRecord.builder()
                .orderId(orderId)
                .userId(userId)
                .amount(amount)
                .sessionId(sessionId)
                .status("PENDING")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
 
        return repo.save(p);
    }
 
    @Override
    public PaymentRecord markSuccess(String sessionId, String paymentIntent, Long orderRefId) {
 
        PaymentRecord p = repo.findBySessionId(sessionId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
 
        // -----------------------
        // 🔥 1. Fetch Order Details
        // -----------------------
        Order order = orderRepo.findById(orderRefId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
 
        // -----------------------
        // 🔥 2. Reduce Each Item Stock
        // -----------------------
        for (OrderItem oi : order.getOrderItems()) {
 
            Items item = oi.getItem();
 
            double available = item.getStock();
            double required = oi.getQuantity();
 
            if (available < required) {
                throw new RuntimeException(
                        item.getName() + " does not have enough stock. Available: " + available
                );
            }
 
            // 🔥 Reduce Stock
            item.setStock(available - required);
 
            itemsRepo.save(item);
        }
 
        // -----------------------
        // 🔥 3. Update Payment Status
        // -----------------------
        p.setStatus("SUCCESS");
        p.setPaymentIntent(paymentIntent);
        p.setOrderRefId(orderRefId);
        p.setUpdatedAt(LocalDateTime.now());
 
        return repo.save(p);
    }
 
    @Override
    public PaymentRecord getByOrderId(String orderId) {
        return repo.findByOrderId(orderId).orElse(null);
    }
 
 }

 