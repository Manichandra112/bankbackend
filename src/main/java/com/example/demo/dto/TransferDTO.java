package com.example.demo.dto;

import java.math.BigDecimal;

import com.example.demo.enums.TransactionSource;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TransferDTO {
	@NotNull
	private String fromaccount;
	
	@NotNull
	private String toaccount;
	
	 @NotNull
	 @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
	    private BigDecimal amount;

	 @NotNull
	    private TransactionSource source;
	
}
