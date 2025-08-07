package com.example.ecommerce_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.ecommerce_backend.model.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
	Optional<User> findByEmail(String email);

	// OR (if not using Optional)

    
}

