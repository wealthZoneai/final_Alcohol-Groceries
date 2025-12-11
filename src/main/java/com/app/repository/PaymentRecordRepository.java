package com.app.repository;
 
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.app.entity.PaymentRecord;
 
public interface PaymentRecordRepository extends JpaRepository<PaymentRecord, Long> {
 
    Optional<PaymentRecord> findBySessionId(String sessionId);
 
    Optional<PaymentRecord> findByOrderId(String orderId);

}

 