package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.RegisterResponseDTO;
import com.example.demo.dto.UserRegistrationDTO;
import com.example.demo.service.UserService;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    // 🔥 ADMIN → create employee
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/create-employee")
    public String createEmployee(@RequestBody UserRegistrationDTO dto) {
        userService.createEmployee(dto);
        return "Employee created successfully";
    }

    // 🔥 ADMIN + EMPLOYEE → create customer
    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE')")
    @PostMapping("/create-customer")
    public RegisterResponseDTO createCustomer(@RequestBody UserRegistrationDTO dto) {
        return userService.createCustomerByStaff(dto);
    }
}
