package com.example.demo.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.demo.dto.CardInfoDTO;
import com.example.demo.dto.CardRequestDTO;
import com.example.demo.enums.CardStatus;
import com.example.demo.model.Account;
import com.example.demo.model.Card;
import com.example.demo.model.User;
import com.example.demo.repository.AccountRepo;
import com.example.demo.repository.CardRepo;
import com.example.demo.repository.UserRepo;

@Service
public class CardService {
	
	@Autowired
   private CardRepo cardRepository;
	
	@Autowired 
	private AccountRepo accountrepo;
	
	@Autowired
	private UserRepo userRepo;
	
	@Autowired
	private BCryptPasswordEncoder encoder;

    public Card createCard(Account account,CardRequestDTO cardrequest) {
    	boolean hasSameTypeCard = account.getCards().stream()
    		    .anyMatch(c -> c.getStatus() == CardStatus.ACTIVE 
    		        && c.getCardType() == cardrequest.getCardType());

    		if (hasSameTypeCard) {
    		    throw new RuntimeException(cardrequest.getCardType() + " card already exists");
    	}
    	
    	if (cardrequest == null || cardrequest.getCardType() == null) {
    		        throw new RuntimeException("Card type is required");
    	}
    		

        Card card = new Card();

        card.setAccount(account);
        card.setStatus(CardStatus.ACTIVE);
        card.setCardNumber(generateCardNumber());
        card.setCvv(generateCVV());
        card.setExpiryDate(generateExpiry());
        card.setCardType(cardrequest.getCardType());
        account.getCards().add(card);

        return cardRepository.save(card);
    }

    private String generateCardNumber() {
        String number;

        do {
            StringBuilder sb = new StringBuilder("4");

            for (int i = 0; i < 15; i++) {
                sb.append((int)(Math.random() * 10));
            }

            number = sb.toString();

        } while (cardRepository.existsByCardNumber(number));

        return format(number);
    }
    
    
    public List<CardInfoDTO> getMyCards(String email) {

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Card> cards = cardRepository.findByAccountUserIdAndStatus(
                user.getId(),
                CardStatus.ACTIVE
        );

        return cards.stream().map(card -> {
            CardInfoDTO dto = new CardInfoDTO();

            String num = card.getCardNumber();
            dto.setCardNumber("XXXX-XXXX-XXXX-" + num.substring(num.length() - 4));
            dto.setStatus(card.getStatus().name());
            dto.setCardType(card.getCardType().name());

            return dto;
        }).toList();
    }
    
    public void blockCard(Long cardId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new RuntimeException("Card not found"));

        card.setStatus(CardStatus.BLOCKED);
        cardRepository.save(card);
    }
    public Card reissueCard(Account account,CardRequestDTO cardrequest) {

        boolean hasActiveCard = account.getCards().stream()
            .anyMatch(c -> c.getStatus() == CardStatus.ACTIVE);

        if (hasActiveCard) {
            throw new RuntimeException("Active card exists. Please block it first.");
        }

        Card newCard = createCard(account,cardrequest);


        return newCard;
    }

    private String format(String number) {
        return number.replaceAll("(.{4})", "$1-").substring(0, 19);
    }

    private String generateCVV() {
        return String.valueOf(100 + (int)(Math.random() * 900));
    }

    private String generateExpiry() {
        return LocalDate.now().plusYears(5)
                .format(DateTimeFormatter.ofPattern("MM/yy"));
    }
    
    public void blockCardByAccount(String accountNumber) {

        Account account  = accountrepo.findByAccountNumber(accountNumber)
        		.orElseThrow(() -> new RuntimeException("Account not found"));

        Card card = account.getCards().stream()
                .filter(c -> c.getStatus() == CardStatus.ACTIVE)
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No active card found"));


        card.setStatus(CardStatus.BLOCKED);
        cardRepository.save(card);
    }
    public void setPinForActiveCard(String email, String pin) {

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Account account = accountrepo.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Account not found"));

        Card card = account.getCards().stream()
                .filter(c -> c.getStatus() == CardStatus.ACTIVE)
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No active card"));

        card.setPin(encoder.encode(pin));

        cardRepository.save(card);
    }
}