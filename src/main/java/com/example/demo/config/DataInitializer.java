package com.example.demo.config;

import java.time.LocalDateTime;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.demo.enums.Role;
import com.example.demo.enums.UserStatus;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepo;


@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initAdmin( UserRepo userRepo, PasswordEncoder passwordEncoder) {
        return args -> {

            // check if admin already exists
            if (userRepo.findByEmail("admin@bank.com").isEmpty()) {

                User admin = new User();
                admin.setFullname("Bank Admin");
                admin.setEmail("admin@bank.com");
                admin.setMobileNumber("0000000000");
                admin.setPassword(passwordEncoder.encode("Admin@123"));
                admin.setRole(Role.ADMIN);
                admin.setStatus(UserStatus.ACTIVE);
                admin.setActive(true);
                admin.setCreatedAt(LocalDateTime.now());

                userRepo.save(admin);

                System.out.println("✅ Admin created");
            }
        };
    }
}