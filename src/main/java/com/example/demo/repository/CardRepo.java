package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.enums.CardStatus;
import com.example.demo.model.Card;

@Repository
public interface CardRepo extends JpaRepository<Card, Long> {
	 boolean existsByCardNumber(String cardNumber);
	 Optional<Card> findByCardNumber(String cardNumber);
	 
	 List<Card> findByAccountUserIdAndStatus(Long userId, CardStatus status);
}
	