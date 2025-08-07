package com.example.ecommerce_backend.repository;

import com.example.ecommerce_backend.model.Order;
import com.example.ecommerce_backend.model.OrderItem;

import jakarta.transaction.Transactional;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
	@Modifying
	@Transactional
	@Query("DELETE FROM OrderItem oi WHERE oi.product.id = :productId")
	void deleteItemsByProductId(@Param("productId") Long productId);
	List<OrderItem> findByOrder(Order order);


}
