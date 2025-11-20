package com.example.ecommerce_be.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "staffs")
public class Staff {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 100)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(unique = true, nullable = false, length = 100)
    private String email;

    @Column(length = 100)
    private String phone;

    @Column(length = 100)
    private String address;

    @Column(length = 500)
    private String avatar;

    @Column(length = 100, nullable = false)
    private String fullName;

    @Column(nullable = false, length = 10)
    private ERole role;

    @Column(nullable = false)
    private Boolean status;

    private LocalDateTime create_at;

    @PrePersist
    protected void onCreate() {
        create_at = LocalDateTime.now();
    }

    public void setRole(com.example.Fashion_Web.model.ERole eRole) {

    }
}