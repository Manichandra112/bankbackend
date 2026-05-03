package com.example.demo.service;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.TransactionResponseDTO;
import com.example.demo.enums.TransactionSource;
import com.example.demo.enums.TransactionStatus;
import com.example.demo.enums.TransactionType;
import com.example.demo.model.Account;
import com.example.demo.model.Transaction;
import com.example.demo.repository.TransactionRepo;

@Service
public class TransactionService {
	@Autowired
	private TransactionRepo transactionRepo;
	
		
	 @Transactional(propagation = Propagation.REQUIRES_NEW)
	 public void createTransaction(Account from, Account to,
             BigDecimal amount,
             TransactionType type,
             TransactionSource source,
             TransactionStatus status) {

		 Transaction trx = new Transaction();
		 	trx.setFromAccount(from);
		 	trx.setToAccount(to);
		 	trx.setAmount(amount);
		 	trx.setType(type);
		 	trx.setSource(source);
		 	trx.setStatus(status);

		 	transactionRepo.save(trx);
	 }
	 
	 public TransactionResponseDTO mapToDTO(Transaction trx) {

		    TransactionResponseDTO dto = new TransactionResponseDTO();

		    dto.setFromAccount(
		        trx.getFromAccount() != null ? trx.getFromAccount().getAccountNumber() : null
		    );

		    dto.setToAccount(
		        trx.getToAccount() != null ? trx.getToAccount().getAccountNumber() : null
		    );

		    dto.setAmount(trx.getAmount());
		    dto.setType(trx.getType().name());
		    dto.setStatus(trx.getStatus().name());
		    dto.setSource(trx.getSource().name());
		    dto.setReferenceNumber(trx.getReferenceNumber());
		    dto.setCreatedAt(trx.getCreatedAt());

		    return dto;
		}
	 
	

	
	
	
}
