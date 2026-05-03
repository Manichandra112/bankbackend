package com.example.demo.dto;

import lombok.Data;

@Data
public class RegisterResponseDTO {
	 private Long userId;
	    private String fullname;
	    private String email;
	    private AccountInfoDTO account;

}
