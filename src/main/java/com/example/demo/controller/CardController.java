package com.example.demo.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.CardInfoDTO;
import com.example.demo.dto.CardRequestDTO;
import com.example.demo.dto.PinDTO;
import com.example.demo.model.Account;
import com.example.demo.model.Card;
import com.example.demo.service.AccountService;
import com.example.demo.service.CardService;

@RestController
@RequestMapping("/card")

public class CardController {
	@Autowired
	private CardService cardservice;
	
	@Autowired
	private AccountService accountservice;
	
	@PostMapping("/newcard/{accountNumber}")
	public Card requestCard(@PathVariable String accountNumber,  @RequestBody CardRequestDTO cardrequest) {
	    Account account = accountservice.getAccountByNumber(accountNumber);
	    return cardservice.createCard(account,cardrequest);
	}
	
	@PutMapping("/blockcard/{accountNumber}")
    public String blockByAccount(@PathVariable String accountNumber) {
        cardservice.blockCardByAccount(accountNumber);
        return "Card blocked successfully";
    }
	
	@PostMapping("/set-pin")
	public String setPin(@RequestBody PinDTO dto, Authentication auth) {

	    String email = auth.getName();

	    cardservice.setPinForActiveCard(email, dto.getPin());

	    return "PIN set successfully";
	}
	@GetMapping("/my-cards")
	public List<CardInfoDTO> getMyCards(Authentication auth) {

	    String email = auth.getName();

	    return cardservice.getMyCards(email);
	}
}
