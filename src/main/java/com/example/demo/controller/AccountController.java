package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.AccountInfoDTO;
import com.example.demo.dto.DepositDTO;
import com.example.demo.dto.TransferDTO;
import com.example.demo.dto.UserDepositDTO;
import com.example.demo.dto.UserWithdrawDTO;
import com.example.demo.dto.WithdrawDTO;
import com.example.demo.model.Account;
import com.example.demo.service.AccountService;

import jakarta.validation.Valid;
@RestController
@RequestMapping("/accounts")
public class AccountController {

    @Autowired
    private AccountService accountservice;

    // ================= CUSTOMER =================

    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping("/deposit")
    public Account deposit(@Valid @RequestBody UserDepositDTO dto, Authentication auth) {
        String email = auth.getName();
        return accountservice.depositForUser(email, dto);
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping("/withdraw")
    public Account withdraw(@Valid @RequestBody UserWithdrawDTO dto, Authentication auth) {
        String email = auth.getName();
        return accountservice.withdrawForUser(email, dto);
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping("/transfer")
    public Account transfer(@Valid @RequestBody TransferDTO dto, Authentication auth) {
        String email = auth.getName();
        return accountservice.transferForUser(email, dto);
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/my-account")
    public AccountInfoDTO getMyAccount(Authentication auth) {
        String email = auth.getName();
        return accountservice.getMyAccount(email);
    }

    // ================= ADMIN =================

    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE')")
    @PostMapping("/admin/deposit")
    public Account depositAdmin(@Valid @RequestBody DepositDTO dto) {
        return accountservice.deposit(dto);
    }

    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE')")
    @PostMapping("/admin/withdraw")
    public Account withdrawAdmin(@Valid @RequestBody WithdrawDTO dto) {
        return accountservice.withdraw(dto);
    }

    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE')")
    @PostMapping("/admin/transfer")
    public Account transferAdmin(@Valid @RequestBody TransferDTO dto) {
        return accountservice.transfer(dto);
    }
}