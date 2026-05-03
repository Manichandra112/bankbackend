package com.example.demo.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.TransactionResponseDTO;
import com.example.demo.service.AccountService;
import com.example.demo.service.TransactionService;

@RestController
@RequestMapping("/transactions")
public class TransactionController {
	@Autowired
	private TransactionService transactionservice;
	
	@Autowired
	private AccountService accountservice;
	
	@GetMapping("/{accountnumber}")
	public List<TransactionResponseDTO> getTransactions(@PathVariable String accountnumber){
		 return accountservice.getTransactions(accountnumber);
		 
	 }
	
	
}
