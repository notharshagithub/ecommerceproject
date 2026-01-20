package com.example.ecommerce.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "cart_items")
public class CartItem {
    
    @Id
    private String id;
    
    private String userId;
    
    private String productId;
    
    private Integer quantity;
    
    // Transient field to hold product details when fetching cart
    @DocumentReference(lazy = true)
    private Product product;
}
