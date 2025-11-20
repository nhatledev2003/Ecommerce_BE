package com.example.ecommerce_be.model;

import jakarta.persistence.*;
import lombok.Data;


import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = true, length = 100)
    private String username;

    @Column
    private String password;



    @Column(unique = true, nullable = false, length = 100)
    private String email;

    @Column(length = 100)
    private String phone;

    @Column(length = 100)
    private String address;

    @Column(length = 100)
    private String avatar;

    @Column(length = 100, nullable = true)
    private String fullName;

    @Column(nullable = true)
    private Boolean status = false;

    @Enumerated(EnumType.STRING)
    private AuthProvider provider; // Enum for auth provider (LOCAL, GOOGLE, etc.)

    @Column(name = "provider_id")
    private String providerId;


    private LocalDateTime create_at;

    @PrePersist
    protected void onCreate() {
        create_at = LocalDateTime.now();
    }
}

