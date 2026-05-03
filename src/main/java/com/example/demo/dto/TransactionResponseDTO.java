package com.example.demo.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class TransactionResponseDTO {
	private String fromAccount;
    private String toAccount;
    private BigDecimal amount;
    private String type;
    private String status;
    private String source;
    private String referenceNumber;
    private LocalDateTime createdAt;
}
