package com.example.ecommerce_be.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "discount_codes")
public class DiscountCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private int percentage;
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDate expirationDate;

    private boolean expired;

    @PrePersist
    @PreUpdate
    public void updateExpiredStatus() {
        if (expirationDate != null) {
            this.expired = expirationDate.isBefore(LocalDate.now());
        }
    }
}