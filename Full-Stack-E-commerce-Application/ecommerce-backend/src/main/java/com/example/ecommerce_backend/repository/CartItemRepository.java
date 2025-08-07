package com.example.ecommerce_backend.repository;

import com.example.ecommerce_backend.model.CartItem;
import com.example.ecommerce_backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByUser(User user);
    List<CartItem> findByUserAndProductId(User user, Long productId);

}
