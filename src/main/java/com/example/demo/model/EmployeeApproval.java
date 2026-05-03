package com.example.demo.model;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "employee_approvals")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmployeeApproval {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "employee_id")
    private User employee;

    @ManyToOne
    @JoinColumn(name = "approved_by")
    private User manager;

    private String status; 

    private String remarks;

    private LocalDateTime approvedAt;
}


