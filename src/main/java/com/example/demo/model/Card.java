package com.example.demo.model;

import java.time.LocalDateTime;

import com.example.demo.enums.CardStatus;
import com.example.demo.enums.CardType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="cards")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Card {
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "card_number", unique = true, nullable = false)
    private String cardNumber;

    @Column(nullable = false)
    private String cvv;

    @Column(name = "expiry_date", nullable = false)
    private String expiryDate;

    @ManyToOne
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

//    @Column(nullable = false)
    private String pin; // 🔥 store encrypted
    
    @Enumerated(EnumType.STRING)
    private CardType cardType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CardStatus status;
    
    @Column(name = "issued_at")
    private LocalDateTime issuedAt;
    
    @PrePersist
    public void onCreate() {
        this.issuedAt = LocalDateTime.now();
    }
	    
	    
}
