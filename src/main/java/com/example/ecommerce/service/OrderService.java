package com.example.ecommerce.service;

import com.example.ecommerce.dto.CartItemResponse;
import com.example.ecommerce.dto.CreateOrderRequest;
import com.example.ecommerce.model.Order;
import com.example.ecommerce.model.OrderItem;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final ProductService productService;
    
    @Transactional
    public Order createOrder(CreateOrderRequest request) {
        log.info("Creating order for user: {}", request.getUserId());
        
        // Get cart items
        List<CartItemResponse> cartItems = cartService.getCartItems(request.getUserId());
        if (cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }
        
        // Create order items and calculate total
        List<OrderItem> orderItems = new ArrayList<>();
        double totalAmount = 0.0;
        
        for (CartItemResponse cartItem : cartItems) {
            Product product = cartItem.getProduct();
            
            // Check stock availability
            if (product.getStock() < cartItem.getQuantity()) {
                throw new RuntimeException("Insufficient stock for product: " + product.getName() 
                        + ". Available: " + product.getStock());
            }
            
            // Create order item
            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(product.getId());
            orderItem.setProductName(product.getName());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPrice(product.getPrice());
            
            orderItems.add(orderItem);
            totalAmount += product.getPrice() * cartItem.getQuantity();
            
            // Update product stock
            productService.updateStock(product.getId(), cartItem.getQuantity());
        }
        
        // Create order with status CREATED
        Order order = new Order(request.getUserId(), totalAmount, "CREATED", orderItems);
        Order savedOrder = orderRepository.save(order);
        
        // Clear cart after order is created
        cartService.clearCart(request.getUserId());
        
        log.info("Order created with ID: {}, Total: {}", savedOrder.getId(), totalAmount);
        return savedOrder;
    }
    
    public Order getOrderById(String orderId) {
        log.info("Fetching order: {}", orderId);
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + orderId));
    }
    
    public List<Order> getUserOrders(String userId) {
        log.info("Fetching orders for user: {}", userId);
        return orderRepository.findByUserId(userId);
    }
    
    @Transactional
    public Order updateOrderStatus(String orderId, String status) {
        log.info("Updating order {} status to {}", orderId, status);
        Order order = getOrderById(orderId);
        order.setStatus(status);
        return orderRepository.save(order);
    }
    
    @Transactional
    public Order cancelOrder(String orderId) {
        log.info("Cancelling order: {}", orderId);
        Order order = getOrderById(orderId);
        
        if ("PAID".equals(order.getStatus())) {
            throw new RuntimeException("Cannot cancel paid order");
        }
        
        // Restore stock
        for (OrderItem item : order.getItems()) {
            Product product = productService.getProductById(item.getProductId());
            product.setStock(product.getStock() + item.getQuantity());
            log.info("Restored stock for product {}: +{}", product.getName(), item.getQuantity());
        }
        
        order.setStatus("CANCELLED");
        return orderRepository.save(order);
    }
}
