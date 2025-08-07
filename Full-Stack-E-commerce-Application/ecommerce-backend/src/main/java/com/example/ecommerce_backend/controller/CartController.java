package com.example.ecommerce_backend.controller;

import com.example.ecommerce_backend.model.CartItem;
import com.example.ecommerce_backend.model.Product;
import com.example.ecommerce_backend.model.User;
import com.example.ecommerce_backend.repository.CartItemRepository;
import com.example.ecommerce_backend.repository.ProductRepository;
import com.example.ecommerce_backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/add")
    public ResponseEntity<String> addToCart(
            @RequestParam Long productId,
            @RequestParam int quantity,
            Authentication authentication
    ) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElse(null);
        Product product = productRepository.findById(productId).orElse(null);

        if (user == null || product == null) {
            return ResponseEntity.badRequest().body("User or product not found");
        }

        // Check if item already exists in cart
        List<CartItem> existingItems = cartItemRepository.findByUserAndProductId(user, productId);

        if (!existingItems.isEmpty()) {
            // If it exists, update the quantity
            CartItem existingItem = existingItems.get(0); // only first is used
            existingItem.setQuantity(existingItem.getQuantity() + quantity);
            cartItemRepository.save(existingItem);
        } else {
            // If it doesn't exist, create a new one
            CartItem newItem = new CartItem(user, product, quantity);
            cartItemRepository.save(newItem);
        }

        return ResponseEntity.ok("Product added/updated in cart");
    }


    @GetMapping("/all")
    public List<CartItem> getCartItems(Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElse(null);
        return cartItemRepository.findByUser(user);
    }

    @DeleteMapping("/remove")
    @PreAuthorize("hasAuthority('USER')")
    public ResponseEntity<?> removeFromCart(@RequestParam Long productId, Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElseThrow();

        List<CartItem> cartItems = cartItemRepository.findByUserAndProductId(user, productId);

        if (cartItems.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Item not found in cart");
        }

        cartItemRepository.deleteAll(cartItems);
        return ResponseEntity.ok("Item(s) removed from cart");
    }

    @DeleteMapping("/clear")
    @PreAuthorize("hasAuthority('USER')")
    public ResponseEntity<?> clearCart(Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElseThrow();

        List<CartItem> cartItems = cartItemRepository.findByUser(user);
        cartItemRepository.deleteAll(cartItems);

        return ResponseEntity.ok("Cart cleared successfully");
    }
    
    @PostMapping("/update")
    @PreAuthorize("hasAuthority('USER')")
    public ResponseEntity<?> updateCart(
            @RequestParam Long productId,
            @RequestParam int quantity,
            Authentication authentication
    ) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElseThrow();

        List<CartItem> cartItems = cartItemRepository.findByUserAndProductId(user, productId);

        if (cartItems.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Item not found in cart");
        }

        CartItem item = cartItems.get(0); // Only one item per user-product
        if (quantity <= 0) {
            cartItemRepository.delete(item);
            return ResponseEntity.ok("Item removed from cart");
        } else {
            item.setQuantity(quantity);
            cartItemRepository.save(item);
            return ResponseEntity.ok("Cart updated successfully");
        }
    }

}
