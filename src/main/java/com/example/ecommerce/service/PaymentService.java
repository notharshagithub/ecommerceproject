package com.example.ecommerce.service;

import com.example.ecommerce.config.PaymentConfig;
import com.example.ecommerce.dto.CreatePaymentRequest;
import com.example.ecommerce.dto.PaymentWebhookRequest;
import com.example.ecommerce.model.Order;
import com.example.ecommerce.model.Payment;
import com.example.ecommerce.repository.PaymentRepository;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {
    
    private final PaymentRepository paymentRepository;
    private final OrderService orderService;
    private final PaymentConfig paymentConfig;
    private final RestTemplate restTemplate;
    
    @Transactional
    public Payment createPayment(CreatePaymentRequest request) {
        log.info("Creating payment for order: {}", request.getOrderId());
        
        // Validate order exists and is in CREATED status
        Order order = orderService.getOrderById(request.getOrderId());
        if (!"CREATED".equals(order.getStatus())) {
            throw new RuntimeException("Order is not in CREATED status. Current status: " + order.getStatus());
        }
        
        // Check if payment already exists for this order
        if (paymentRepository.findByOrderId(request.getOrderId()).isPresent()) {
            throw new RuntimeException("Payment already exists for this order");
        }
        
        Payment payment;
        
        if (paymentConfig.getRazorpay().isEnabled()) {
            // Use Razorpay
            payment = createRazorpayPayment(request);
        } else if (paymentConfig.getMock().isEnabled()) {
            // Use Mock Payment Service
            payment = createMockPayment(request);
        } else {
            throw new RuntimeException("No payment service is enabled");
        }
        
        return paymentRepository.save(payment);
    }
    
    private Payment createRazorpayPayment(CreatePaymentRequest request) {
        log.info("Creating Razorpay payment for order: {}", request.getOrderId());
        
        try {
            RazorpayClient razorpayClient = new RazorpayClient(
                    paymentConfig.getRazorpay().getKeyId(),
                    paymentConfig.getRazorpay().getKeySecret()
            );
            
            // Create Razorpay order
            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", (int)(request.getAmount() * 100)); // Amount in paise
            orderRequest.put("currency", "INR");
            orderRequest.put("receipt", request.getOrderId());
            
            com.razorpay.Order razorpayOrder = razorpayClient.orders.create(orderRequest);
            
            String razorpayOrderId = razorpayOrder.get("id");
            log.info("Razorpay order created: {}", razorpayOrderId);
            
            Payment payment = new Payment(
                    request.getOrderId(),
                    request.getAmount(),
                    "PENDING",
                    null
            );
            payment.setRazorpayOrderId(razorpayOrderId);
            
            return payment;
            
        } catch (RazorpayException e) {
            log.error("Razorpay error: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to create Razorpay payment: " + e.getMessage());
        }
    }
    
    private Payment createMockPayment(CreatePaymentRequest request) {
        log.info("Creating Mock payment for order: {}", request.getOrderId());
        
        // Generate mock payment ID
        String paymentId = "pay_mock_" + java.util.UUID.randomUUID().toString().substring(0, 8);
        
        Payment payment = new Payment(
                request.getOrderId(),
                request.getAmount(),
                "PENDING",
                paymentId
        );
        
        log.info("Mock payment created: {}", paymentId);
        
        // Simulate async payment processing - auto-complete after 3 seconds
        final String orderId = request.getOrderId();
        final String finalPaymentId = paymentId;
        final Double amount = request.getAmount();
        
        new Thread(() -> {
            try {
                Thread.sleep(3000); // 3 second delay
                log.info("Processing mock payment webhook for order: {}", orderId);
                
                // Auto-trigger webhook
                PaymentWebhookRequest webhook = new PaymentWebhookRequest();
                webhook.setOrderId(orderId);
                webhook.setPaymentId(finalPaymentId);
                webhook.setStatus("SUCCESS");
                webhook.setAmount(amount);
                
                handlePaymentWebhook(webhook);
                log.info("Mock payment auto-completed for order: {}", orderId);
                
            } catch (Exception e) {
                log.error("Error in mock payment processing: {}", e.getMessage(), e);
            }
        }).start();
        
        return payment;
    }
    
    @Transactional
    public void handlePaymentWebhook(PaymentWebhookRequest webhook) {
        log.info("Processing payment webhook for order: {}", webhook.getOrderId());
        
        // Find payment by order ID
        Payment payment = paymentRepository.findByOrderId(webhook.getOrderId())
                .orElseThrow(() -> new RuntimeException("Payment not found for order: " + webhook.getOrderId()));
        
        // Update payment status
        payment.setStatus(webhook.getStatus());
        if (webhook.getPaymentId() != null) {
            payment.setPaymentId(webhook.getPaymentId());
        }
        paymentRepository.save(payment);
        
        // Update order status based on payment status
        if ("SUCCESS".equals(webhook.getStatus())) {
            orderService.updateOrderStatus(webhook.getOrderId(), "PAID");
            log.info("Order {} marked as PAID", webhook.getOrderId());
        } else if ("FAILED".equals(webhook.getStatus())) {
            orderService.updateOrderStatus(webhook.getOrderId(), "FAILED");
            log.info("Order {} marked as FAILED", webhook.getOrderId());
        }
    }
    
    @Transactional
    public void handleRazorpayWebhook(PaymentWebhookRequest webhook) {
        log.info("Processing Razorpay webhook - Event: {}", webhook.getEvent());
        
        if (webhook.getPayload() == null || webhook.getPayload().getPayment() == null) {
            log.error("Invalid Razorpay webhook payload");
            return;
        }
        
        PaymentWebhookRequest.RazorpayPayload.RazorpayPayment razorpayPayment = 
                webhook.getPayload().getPayment();
        
        // Find payment by Razorpay order ID
        Payment payment = paymentRepository.findByRazorpayOrderId(razorpayPayment.getOrder_id())
                .orElseThrow(() -> new RuntimeException("Payment not found for Razorpay order: " 
                        + razorpayPayment.getOrder_id()));
        
        // Update payment status
        String status = "captured".equals(razorpayPayment.getStatus()) ? "SUCCESS" : "FAILED";
        payment.setStatus(status);
        payment.setPaymentId(razorpayPayment.getId());
        paymentRepository.save(payment);
        
        // Update order status
        if ("SUCCESS".equals(status)) {
            orderService.updateOrderStatus(payment.getOrderId(), "PAID");
            log.info("Order {} marked as PAID via Razorpay", payment.getOrderId());
        } else {
            orderService.updateOrderStatus(payment.getOrderId(), "FAILED");
            log.info("Order {} marked as FAILED via Razorpay", payment.getOrderId());
        }
    }
    
    public Payment getPaymentByOrderId(String orderId) {
        return paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Payment not found for order: " + orderId));
    }
}
