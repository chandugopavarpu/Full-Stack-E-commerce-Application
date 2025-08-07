package com.example.ecommerce_backend.controller;

import com.example.ecommerce_backend.model.*;
import com.example.ecommerce_backend.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ProductRepository productRepository;

    @PostMapping("/place")
    public ResponseEntity<String> placeOrder(Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElse(null);

        List<CartItem> cartItems = cartItemRepository.findByUser(user);

        if (cartItems.isEmpty()) {
            return ResponseEntity.badRequest().body("Cart is empty");
        }

        double total = 0;
        for (CartItem item : cartItems) {
            total += item.getProduct().getPrice() * item.getQuantity();
        }

        Order order = new Order(LocalDateTime.now(), user, total);
        order = orderRepository.save(order); // Save to get ID

        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem item : cartItems) {
            OrderItem orderItem = new OrderItem(order, item.getProduct(), item.getQuantity());
            orderItems.add(orderItem);
        }

        orderItemRepository.saveAll(orderItems);

        cartItemRepository.deleteAll(cartItems);

        return ResponseEntity.ok("Order placed successfully!");
    }
    
    @PostMapping("/place-product")
    public ResponseEntity<String> placeOrderForProduct(
            @RequestParam Long productId,
            Authentication authentication) {

        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElse(null);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not found");
        }

        Product product = productRepository.findById(productId).orElse(null);
        if (product == null) {
            return ResponseEntity.badRequest().body("Product not found");
        }

        // Create a new order for a single product
        double total = product.getPrice(); // assuming quantity = 1

        Order order = new Order(LocalDateTime.now(), user, total);
        order = orderRepository.save(order); // Save to get ID

        OrderItem orderItem = new OrderItem(order, product, 1); // quantity = 1
        orderItemRepository.save(orderItem);

        return ResponseEntity.ok("✅ Order placed for product ID: " + productId);
    }

    	
    @GetMapping("/user")
    //@PreAuthorize("hasAuthority('USER')")
    public ResponseEntity<List<Order>> getUserOrders(Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElseThrow();
        List<Order> orders = orderRepository.findByUser(user);
        return ResponseEntity.ok(orders);
    }
    
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('USER')")
    public ResponseEntity<?> getOrderById(@PathVariable Long id, Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElseThrow();

        Optional<Order> optionalOrder = orderRepository.findById(id);
        if (optionalOrder.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Order not found");
        }

        Order order = optionalOrder.get();

        if (!order.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied to this order");
        }

        return ResponseEntity.ok(order);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('USER')")
    public ResponseEntity<?> deleteOrder(@PathVariable Long id, Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElseThrow();

        Optional<Order> optionalOrder = orderRepository.findById(id);
        if (optionalOrder.isPresent()) {
            Order order = optionalOrder.get();
            if (!order.getUser().getId().equals(user.getId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("You can only delete your own orders.");
            }

            orderRepository.delete(order);
            return ResponseEntity.ok("Order deleted successfully");
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/item/{itemId}")
    @PreAuthorize("hasAuthority('USER')")
    public ResponseEntity<?> deleteOrderItem(@PathVariable Long itemId, Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElseThrow();

        Optional<OrderItem> optionalItem = orderItemRepository.findById(itemId);
        if (optionalItem.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Order item not found");
        }

        OrderItem orderItem = optionalItem.get();
        Order order = orderItem.getOrder();

        if (!order.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("You can only delete your own order items.");
        }

        // Delete the order item
        orderItemRepository.delete(orderItem);

        // Check if any items are left in the order
        List<OrderItem> remainingItems = orderItemRepository.findByOrder(order);
        if (remainingItems.isEmpty()) {
            orderRepository.delete(order);
            return ResponseEntity.ok("Order item and parent order deleted successfully");
        }

        return ResponseEntity.ok("Order item deleted successfully");
    }



}
