package com.example.demo.dto;


import java.math.BigDecimal;

import com.example.demo.enums.TransactionSource;

import lombok.Data;

@Data
public class UserDepositDTO {

    private BigDecimal amount;
    private TransactionSource source;

    // only for ATM
    private String pin;
}
