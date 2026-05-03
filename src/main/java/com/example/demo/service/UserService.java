package com.example.demo.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.demo.dto.AccountInfoDTO;
import com.example.demo.dto.CardInfoDTO;
import com.example.demo.dto.LoginRequestDTO;
import com.example.demo.dto.LoginResponseDTO;
import com.example.demo.dto.RegisterResponseDTO;
import com.example.demo.dto.UserProfileDTO;
import com.example.demo.dto.UserRegistrationDTO;
import com.example.demo.enums.Role;
import com.example.demo.enums.UserStatus;
import com.example.demo.model.Account;
import com.example.demo.model.Card;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepo;
import com.example.demo.security.JwtUtil;

@Service
public class UserService {

    @Autowired
    private UserRepo userrepo;

    @Autowired
    private AccountService accountService;

    @Autowired
    private JwtUtil jwtutil;

    @Autowired
    private BCryptPasswordEncoder encoder;

    // 🔥 REGISTER
    public RegisterResponseDTO createaccount(UserRegistrationDTO dto) {

        if (userrepo.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        if (userrepo.existsByMobileNumber(dto.getMobileNumber())) {
            throw new RuntimeException("Mobile already exists");
        }

        User user = new User();
        user.setFullname(dto.getFullname());
        user.setEmail(dto.getEmail());
        user.setMobileNumber(dto.getMobileNumber());
        user.setPassword(encoder.encode(dto.getPassword()));
        user.setCity(dto.getCity());
        user.setState(dto.getState());
        user.setPincode(dto.getPincode());
        user.setRole(Role.CUSTOMER);
        user.setStatus(UserStatus.ACTIVE);

        User savedUser = userrepo.save(user);

        // ✅ create account (and later card)
        accountService.createAccount(savedUser);

        return mapToDTO(savedUser);
    }

    // 🔥 GET USERS
    public List<User> getusers() {
        return userrepo.findAll();
    }

    public RegisterResponseDTO mapToDTO(User user) {

        Account account = user.getAccounts().get(0);
        Card card = account.getCards().get(0);

        // 🔹 Card DTO
        CardInfoDTO cardDTO = new CardInfoDTO();
        String cardNum = card.getCardNumber();
        cardDTO.setCardNumber("XXXX-XXXX-XXXX-" + cardNum.substring(cardNum.length() - 4));
        cardDTO.setStatus(card.getStatus().name());

        // 🔹 Account DTO
        AccountInfoDTO accDTO = new AccountInfoDTO();
        accDTO.setAccountNumber(account.getAccountNumber());
        accDTO.setBalance(account.getBalance());
        accDTO.setCard(cardDTO);

        // 🔹 Main DTO
        RegisterResponseDTO dto = new RegisterResponseDTO();
        dto.setUserId(user.getId());
        dto.setFullname(user.getFullname());
        dto.setEmail(user.getEmail());
        dto.setAccount(accDTO);

        return dto;
    }
    // 🔥 LOGIN (SIMPLE TOKEN ONLY)
    public LoginResponseDTO login(LoginRequestDTO dto) {

        User user = userrepo.findByEmail(dto.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 🔥 1. system-level check
        if (!user.isActive()) {
            throw new RuntimeException("User disabled");
        }

        // 🔥 2. business-level check
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new RuntimeException("User blocked");
        }

        // 🔥 3. password check
        if (!encoder.matches(dto.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        // 🔥 4. generate JWT with role
        String token = jwtutil.generateToken(
                user.getEmail(),
                user.getRole().name()
        );

        LoginResponseDTO res = new LoginResponseDTO();
        res.setToken(token);
        res.setRole(user.getRole().name()); 
        res.setMessage("Login successful");

        return res;
    }
    public void createEmployee(UserRegistrationDTO dto) {

        if (userrepo.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        if (userrepo.existsByMobileNumber(dto.getMobileNumber())) {
            throw new RuntimeException("Mobile already exists");
        }

        User emp = new User();
        emp.setFullname(dto.getFullname());
        emp.setEmail(dto.getEmail());
        emp.setMobileNumber(dto.getMobileNumber());
        emp.setPassword(encoder.encode(dto.getPassword()));
        emp.setCity(dto.getCity());
        emp.setState(dto.getState());
        emp.setPincode(dto.getPincode());
        emp.setRole(Role.EMPLOYEE);
        emp.setStatus(UserStatus.ACTIVE);
        emp.setActive(true);

        userrepo.save(emp);
    }
    public RegisterResponseDTO createCustomerByStaff(UserRegistrationDTO dto) {

        if (userrepo.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        if (userrepo.existsByMobileNumber(dto.getMobileNumber())) {
            throw new RuntimeException("Mobile already exists");
        }

        User user = new User();
        user.setFullname(dto.getFullname());
        user.setEmail(dto.getEmail());
        user.setMobileNumber(dto.getMobileNumber());
        user.setPassword(encoder.encode(dto.getPassword()));
        user.setCity(dto.getCity());
        user.setState(dto.getState());
        user.setPincode(dto.getPincode());
        user.setRole(Role.CUSTOMER);
        user.setStatus(UserStatus.ACTIVE);
        user.setActive(true);

        User savedUser = userrepo.save(user);

        accountService.createAccount(savedUser);

        return mapToDTO(savedUser);
    }
    public UserProfileDTO getCurrentUser(String email) {

        User user = userrepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return new UserProfileDTO(
                user.getFullname(),
                user.getEmail(),
                user.getMobileNumber(),
                user.getCity(),
                user.getState()
        );
    }
}