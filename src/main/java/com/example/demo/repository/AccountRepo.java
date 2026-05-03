package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.model.Account;

@Repository
public interface AccountRepo extends JpaRepository<Account,Long>{
	Optional<Account> findByAccountNumber(String accountNumber);
	Optional<Account> findByUserId(Long userId);
}
