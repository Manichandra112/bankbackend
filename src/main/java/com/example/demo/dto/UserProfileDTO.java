package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserProfileDTO {

    private String fullname;
    private String email;
    private String mobileNumber;
    private String city;
    private String state;
}