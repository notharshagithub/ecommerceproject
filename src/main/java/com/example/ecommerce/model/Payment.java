package com.example.ecommerce.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "payments")
public class Payment {
    
    @Id
    private String id;
    
    private String orderId;
    
    private Double amount;
    
    private String status; // PENDING, SUCCESS, FAILED
    
    private String paymentId; // External payment ID (Razorpay or Mock)
    
    private String razorpayOrderId; // Only for Razorpay
    
    private Instant createdAt;
    
    public Payment(String orderId, Double amount, String status, String paymentId) {
        this.orderId = orderId;
        this.amount = amount;
        this.status = status;
        this.paymentId = paymentId;
        this.createdAt = Instant.now();
    }
}
