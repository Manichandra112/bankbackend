package com.example.demo.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.demo.dto.AccountInfoDTO;
import com.example.demo.dto.CardRequestDTO;
import com.example.demo.dto.DepositDTO;
import com.example.demo.dto.TransactionResponseDTO;
import com.example.demo.dto.TransferDTO;
import com.example.demo.dto.UserDepositDTO;
import com.example.demo.dto.UserWithdrawDTO;
import com.example.demo.dto.WithdrawDTO;
import com.example.demo.enums.AccountStatus;
import com.example.demo.enums.CardStatus;
import com.example.demo.enums.CardType;
import com.example.demo.enums.TransactionSource;
import com.example.demo.enums.TransactionStatus;
import com.example.demo.enums.TransactionType;
import com.example.demo.model.Account;
import com.example.demo.model.Card;
import com.example.demo.model.Transaction;
import com.example.demo.model.User;
import com.example.demo.repository.AccountRepo;
import com.example.demo.repository.TransactionRepo;
import com.example.demo.repository.UserRepo;

import jakarta.transaction.Transactional;

@Service
public class AccountService {
	@Autowired
	private AccountRepo accountrepo;
	
	@Autowired
	private TransactionService transactionservice;
	
	@Autowired TransactionRepo transactionrepo;
	
	@Autowired
	CardService cardservice;
	
	@Autowired
	private UserRepo userRepo;
	
	 @Autowired
	   private BCryptPasswordEncoder encoder;
	
	
	
	public Account createAccount(User user) {
	    Account account = new Account();
	    account.setUser(user);
	    user.getAccounts().add(account);
	    account.setBalance(BigDecimal.ZERO);
	    account.setStatus(AccountStatus.ACTIVE);

	    Account savedAccount= accountrepo.save(account);
	    CardRequestDTO dto = new CardRequestDTO();
	    dto.setCardType(CardType.DEBIT);

	    cardservice.createCard(savedAccount, dto);
	   

        return savedAccount;
	}
	
	public Account getAccountByNumber(String accountNumber) {
	    return accountrepo.findByAccountNumber(accountNumber)
	            .orElseThrow(() -> new RuntimeException("Account not found"));
	}
	
	
	public AccountInfoDTO getMyAccount(String email) {

	    User user = userRepo.findByEmail(email)
	            .orElseThrow(() -> new RuntimeException("User not found"));

	    Account account = accountrepo.findByUserId(user.getId())
	            .orElseThrow(() -> new RuntimeException("Account not found"));

	    AccountInfoDTO dto = new AccountInfoDTO();

	    dto.setAccountNumber(account.getAccountNumber());
	    dto.setBalance(account.getBalance());
	    dto.setStatus(account.getStatus().name());

	    return dto;
	}
	
	@Transactional
	public Account deposit(DepositDTO dto) {
		Account acc =  accountrepo.findByAccountNumber(dto.getAccountNumber())
		.orElseThrow(() -> new RuntimeException("Account not found"));
		
		acc.setBalance(acc.getBalance().add(dto.getAmount()));
		Account savedacc=  accountrepo.save(acc);
		
		transactionservice.createTransaction(null, savedacc, dto.getAmount(), TransactionType.CREDIT, dto.getSource(), TransactionStatus.SUCCESS);
		return savedacc;
		
	}
	
	@Transactional
	public Account depositForUser(String email, UserDepositDTO dto) {

	    User user = userRepo.findByEmail(email)
	            .orElseThrow(() -> new RuntimeException("User not found"));

	    Account acc = accountrepo.findByUserId(user.getId())
	            .orElseThrow(() -> new RuntimeException("Account not found"));

	    // 🔥 ATM FLOW
	    if (dto.getSource() == TransactionSource.ATM) {

	        Card card = acc.getCards().stream()
	                .filter(c -> c.getStatus() == CardStatus.ACTIVE)
	                .findFirst()
	                .orElseThrow(() -> new RuntimeException("No active card"));

	        if (card.getPin() == null) {
	            throw new RuntimeException("PIN not set");
	        }

	        if (!encoder.matches(dto.getPin(), card.getPin())) {
	            throw new RuntimeException("Invalid PIN");
	        }
	    }

	    // 🔥 ONLINE FLOW (no validation now)
	    if (dto.getSource() == TransactionSource.ONLINE) {
	        // future: OTP / email verification
	    }

	    // 🔥 COMMON LOGIC
	    acc.setBalance(acc.getBalance().add(dto.getAmount()));

	    Account saved = accountrepo.save(acc);

	    transactionservice.createTransaction(
	            null,
	            saved,
	            dto.getAmount(),
	            TransactionType.CREDIT,
	            dto.getSource(),
	            TransactionStatus.SUCCESS
	    );

	    return saved;
	}
	
	@Transactional
	public Account withdrawForUser(String email, UserWithdrawDTO dto) {

	    User user = userRepo.findByEmail(email)
	            .orElseThrow(() -> new RuntimeException("User not found"));

	    Account acc = accountrepo.findByUserId(user.getId())
	            .orElseThrow(() -> new RuntimeException("Account not found"));

	    if (dto.getSource() == TransactionSource.ATM) {

	    	if (dto.getPin() == null) {
	            throw new RuntimeException("PIN is required for ATM");
	        }
	    	
	        Card card = acc.getCards().stream()
	                .filter(c -> c.getStatus() == CardStatus.ACTIVE)
	                .findFirst()
	                .orElseThrow(() -> new RuntimeException("No active card"));

	        if (card.getPin() == null) {
	            throw new RuntimeException("PIN not set");
	        }

	        if (!encoder.matches(dto.getPin(), card.getPin())) {
	            throw new RuntimeException("Invalid PIN");
	        }

	    } else if (dto.getSource() == TransactionSource.ONLINE) {

	        // 🔹 No PIN required
	        // 🔹 Future: OTP / password / 2FA

	    }

	    // 🔥 CHECK BALANCE
	    if (acc.getBalance().compareTo(dto.getAmount()) < 0) {

	        transactionservice.createTransaction(
	                acc, null,
	                dto.getAmount(),
	                TransactionType.DEBIT,
	                dto.getSource(),
	                TransactionStatus.FAILED
	        );

	        throw new RuntimeException("Insufficient balance");
	    }

	    // 🔥 SUCCESS FLOW
	    acc.setBalance(acc.getBalance().subtract(dto.getAmount()));

	    Account saved = accountrepo.save(acc);

	    transactionservice.createTransaction(
	            saved, null,
	            dto.getAmount(),
	            TransactionType.DEBIT,
	            dto.getSource(),
	            TransactionStatus.SUCCESS
	    );

	    return saved;
	}
	

	@Transactional
	public Account withdraw(WithdrawDTO dto) {
		Account acc= accountrepo.findByAccountNumber(dto.getAccountNumber())
				.orElseThrow(() -> new RuntimeException("Account not found"));
		if (acc.getBalance().compareTo(dto.getAmount()) < 0) {

		    transactionservice.createTransaction(
		        acc, null,
		        dto.getAmount(),
		        TransactionType.DEBIT,
		        dto.getSource(),
		        TransactionStatus.FAILED
		    );
		    throw new RuntimeException("Insufficient balance");

		}
		acc.setBalance(acc.getBalance().subtract(dto.getAmount()));
		
		Account newacc = accountrepo.save(acc);
		 
		transactionservice.createTransaction(newacc,null, dto.getAmount(), TransactionType.DEBIT, dto.getSource(), TransactionStatus.SUCCESS);
		
		
		return newacc;	
	}
	
	@Transactional
	public Account transferForUser(String email, TransferDTO dto) {

	    User user = userRepo.findByEmail(email)
	            .orElseThrow(() -> new RuntimeException("User not found"));

	    Account sender = accountrepo.findByUserId(user.getId()).orElseThrow(() -> new RuntimeException("Account not found"));

	    Account receiver = accountrepo.findByAccountNumber(dto.getToaccount())
	            .orElseThrow(() -> new RuntimeException("Receiver not found"));

	    if (sender.getAccountNumber().equals(receiver.getAccountNumber())) {
	        throw new RuntimeException("Cannot transfer to same account");
	    }

	    if (sender.getBalance().compareTo(dto.getAmount()) < 0) {

	        transactionservice.createTransaction(
	                sender, receiver,
	                dto.getAmount(),
	                TransactionType.DEBIT,
	                dto.getSource(),
	                TransactionStatus.FAILED
	        );

	        throw new RuntimeException("Insufficient balance");
	    }

	    sender.setBalance(sender.getBalance().subtract(dto.getAmount()));
	    receiver.setBalance(receiver.getBalance().add(dto.getAmount()));

	    accountrepo.save(sender);
	    accountrepo.save(receiver);

	    transactionservice.createTransaction(
	            sender,
	            receiver,
	            dto.getAmount(),
	            TransactionType.TRANSFER,
	            dto.getSource(),
	            TransactionStatus.SUCCESS
	    );

	    return sender;
	}
	
	@Transactional
	public Account transfer( TransferDTO dto) {
		 Account sender = accountrepo.findByAccountNumber(dto.getFromaccount())
		            .orElseThrow(() -> new RuntimeException("Sender account not found"));	
		 Account receiver = accountrepo.findByAccountNumber(dto.getToaccount())
				 .orElseThrow(()-> new RuntimeException("Receiver account not found"));
		 
		 
		  if (sender.getAccountNumber().equals(receiver.getAccountNumber())) {
		        throw new RuntimeException("Cannot transfer to same account");
		    }
		  
		  if (sender.getStatus() != AccountStatus.ACTIVE || receiver.getStatus() != AccountStatus.ACTIVE) {
		        throw new RuntimeException("One of the accounts is not active");
		    }
		  
		  if (sender.getBalance().compareTo(dto.getAmount()) < 0) {

		        transactionservice.createTransaction(
		                sender, receiver,
		                dto.getAmount(),
		                TransactionType.DEBIT,
		                dto.getSource(),
		                TransactionStatus.FAILED
		        );

		        throw new RuntimeException("Insufficient balance");
		    }
		  
		  sender.setBalance(sender.getBalance().subtract(dto.getAmount()));

		    receiver.setBalance(receiver.getBalance().add(dto.getAmount()));
		    
		    accountrepo.save(sender);
		    accountrepo.save(receiver);
		    
		    transactionservice.createTransaction(
		            sender,
		            receiver,
		            dto.getAmount(),
		            TransactionType.TRANSFER,
		            dto.getSource(),
		            TransactionStatus.SUCCESS
		    );
		 
		 
		 
		 return sender;
	}

	public List<TransactionResponseDTO> getTransactions(String accountnumber) {

	    Account acc = accountrepo.findByAccountNumber(accountnumber)
	            .orElseThrow(() -> new RuntimeException("Account not found"));
	    
	    
	   List<Transaction> list = transactionrepo.findByFromAccountOrToAccountOrderByCreatedAtDesc(acc, acc);

	   return list.stream()
			    .filter(trx -> {

			        // If current account is sender → show only DEBIT
			        if (trx.getFromAccount() != null &&
			            trx.getFromAccount().getAccountNumber().equals(accountnumber)) {

			            return trx.getType() == TransactionType.DEBIT;
			        }

			        // If current account is receiver → show only CREDIT
			        if (trx.getToAccount() != null &&
			            trx.getToAccount().getAccountNumber().equals(accountnumber)) {

			            return trx.getType() == TransactionType.CREDIT;
			        }

			        return false;
			    })
			    .map(trx -> {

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
			    })
			    .toList();
	    }
	
	
	
	
}
