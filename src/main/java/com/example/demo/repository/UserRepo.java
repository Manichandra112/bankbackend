package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.model.User;

@Repository
public interface UserRepo extends JpaRepository<User,Long>{
	boolean existsByEmail(String email);
	boolean existsByMobileNumber(String mobileNumber);
	Optional<User> findByEmail(String email);
}
