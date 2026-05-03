package com.example.demo.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class AccountInfoDTO {
	  private String accountNumber;
	    private BigDecimal balance;
	    private String status;
	    private CardInfoDTO card;

}
