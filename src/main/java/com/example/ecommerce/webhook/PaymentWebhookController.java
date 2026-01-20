package com.example.ecommerce.webhook;

import com.example.ecommerce.dto.ApiResponse;
import com.example.ecommerce.dto.PaymentWebhookRequest;
import com.example.ecommerce.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/webhooks")
@RequiredArgsConstructor
@Slf4j
public class PaymentWebhookController {
    
    private final PaymentService paymentService;
    
    /**
     * Webhook endpoint for Mock Payment Service
     * Called automatically by mock service after payment processing
     */
    @PostMapping("/payment")
    public ResponseEntity<ApiResponse> handlePaymentWebhook(@RequestBody PaymentWebhookRequest webhook) {
        log.info("Received payment webhook for order: {}", webhook.getOrderId());
        
        try {
            paymentService.handlePaymentWebhook(webhook);
            return ResponseEntity.ok(ApiResponse.success("Webhook processed successfully"));
        } catch (Exception e) {
            log.error("Error processing webhook: {}", e.getMessage(), e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to process webhook: " + e.getMessage()));
        }
    }
    
    /**
     * Webhook endpoint for Razorpay
     * Called by Razorpay when payment status changes
     */
    @PostMapping("/razorpay")
    public ResponseEntity<ApiResponse> handleRazorpayWebhook(@RequestBody PaymentWebhookRequest webhook) {
        log.info("Received Razorpay webhook - Event: {}", webhook.getEvent());
        
        try {
            // TODO: Add webhook signature verification for production
            // String signature = request.getHeader("X-Razorpay-Signature");
            // verifyWebhookSignature(payload, signature);
            
            paymentService.handleRazorpayWebhook(webhook);
            return ResponseEntity.ok(ApiResponse.success("Razorpay webhook processed successfully"));
        } catch (Exception e) {
            log.error("Error processing Razorpay webhook: {}", e.getMessage(), e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to process Razorpay webhook: " + e.getMessage()));
        }
    }
}
