package com.example.ecommerce.service;

import com.example.ecommerce.dto.AddToCartRequest;
import com.example.ecommerce.dto.CartItemResponse;
import com.example.ecommerce.model.CartItem;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.repository.CartRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CartService {
    
    private final CartRepository cartRepository;
    private final ProductService productService;
    
    @Transactional
    public CartItem addToCart(AddToCartRequest request) {
        log.info("Adding to cart - User: {}, Product: {}, Quantity: {}", 
                request.getUserId(), request.getProductId(), request.getQuantity());
        
        // Validate product exists and has sufficient stock
        Product product = productService.getProductById(request.getProductId());
        if (product.getStock() < request.getQuantity()) {
            throw new RuntimeException("Insufficient stock. Available: " + product.getStock());
        }
        
        // Check if item already exists in cart
        Optional<CartItem> existingItem = cartRepository.findByUserIdAndProductId(
                request.getUserId(), request.getProductId());
        
        CartItem cartItem;
        if (existingItem.isPresent()) {
            // Update quantity
            cartItem = existingItem.get();
            int newQuantity = cartItem.getQuantity() + request.getQuantity();
            
            if (product.getStock() < newQuantity) {
                throw new RuntimeException("Insufficient stock. Available: " + product.getStock());
            }
            
            cartItem.setQuantity(newQuantity);
            log.info("Updated existing cart item. New quantity: {}", newQuantity);
        } else {
            // Create new cart item
            cartItem = new CartItem();
            cartItem.setUserId(request.getUserId());
            cartItem.setProductId(request.getProductId());
            cartItem.setQuantity(request.getQuantity());
            log.info("Created new cart item");
        }
        
        return cartRepository.save(cartItem);
    }
    
    public List<CartItemResponse> getCartItems(String userId) {
        log.info("Fetching cart items for user: {}", userId);
        List<CartItem> cartItems = cartRepository.findByUserId(userId);
        
        // Fetch product details for each cart item
        return cartItems.stream().map(item -> {
            Product product = productService.getProductById(item.getProductId());
            CartItemResponse response = new CartItemResponse();
            response.setId(item.getId());
            response.setProductId(item.getProductId());
            response.setQuantity(item.getQuantity());
            response.setProduct(product);
            return response;
        }).collect(Collectors.toList());
    }
    
    @Transactional
    public void clearCart(String userId) {
        log.info("Clearing cart for user: {}", userId);
        cartRepository.deleteByUserId(userId);
    }
    
    public void removeCartItem(String cartItemId) {
        log.info("Removing cart item: {}", cartItemId);
        cartRepository.deleteById(cartItemId);
    }
}
