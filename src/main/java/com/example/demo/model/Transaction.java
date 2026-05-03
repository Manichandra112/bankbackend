package com.example.demo.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.example.demo.enums.TransactionSource;
import com.example.demo.enums.TransactionStatus;
import com.example.demo.enums.TransactionType;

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
@Table(name = "transactions")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Sender account (null for deposit)
    @ManyToOne
    @JoinColumn(name = "from_account_id")
    private Account fromAccount;

    // Receiver account (null for withdrawal)
    @ManyToOne
    @JoinColumn(name = "to_account_id")
    private Account toAccount;

    // Amount (must never be null)
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    // CREDIT / DEBIT / TRANSFER
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;

    // SUCCESS / FAILED / PENDING
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionStatus status;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionSource source;	

    // Unique reference ID for each transaction
    @Column(name = "reference_number", unique = true, nullable = false)
    private String referenceNumber;

    // Timestamp of transaction creation
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(length = 255)
    private String description;
    
    @Column(name = "failure_reason")
    private String failureReason;
    
    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();

        if (this.referenceNumber == null) {
            this.referenceNumber = generateReference();
        }
    }
    private String generateReference() {
        return "TXN" + System.currentTimeMillis();
    }
}