package com.packbuddy.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.packbuddy.entities.User;

public interface UserRepository extends JpaRepository<User, Long> {
	// Add this method to your interface
	Optional<User> findByEmail(String email);
}
