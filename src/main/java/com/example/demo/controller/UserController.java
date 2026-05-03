package com.example.demo.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.LoginRequestDTO;
import com.example.demo.dto.LoginResponseDTO;
import com.example.demo.dto.RegisterResponseDTO;
import com.example.demo.dto.UserProfileDTO;
import com.example.demo.dto.UserRegistrationDTO;
import com.example.demo.model.User;
import com.example.demo.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/user")
public class UserController {
	
	@Autowired
	private UserService userservice;
	
	
	
	@PostMapping("/register")
	public RegisterResponseDTO createaccount(@Valid @RequestBody UserRegistrationDTO dto) {
	        return userservice.createaccount(dto);
	    }
	 
	 @PostMapping("/login")
	 public LoginResponseDTO login(@RequestBody LoginRequestDTO dto ) {
		 return userservice.login(dto);
	 }
	 


	 @GetMapping("/me")
	    public UserProfileDTO getCurrentUser(Authentication auth) {
	        String email = auth.getName();
	        return userservice.getCurrentUser(email);
	    }
	 
	 @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE')")
	 
	 @GetMapping("/getusers")
	 public List<User> getallusers(){
		 return userservice.getusers();
	 }
	 
	 
	 
	
}
