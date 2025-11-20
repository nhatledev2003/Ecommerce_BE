package com.example.ecommerce_be.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Data
@Entity
@Table(name = "user_discounts")
public class UserDiscount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    private String userName;

    @ManyToOne
    @JoinColumn(name = "discount_code_id")
    private DiscountCode discountCode;

    private boolean expired;

    @PrePersist
    @PreUpdate
    public void checkExpiration() {
        if (discountCode != null && discountCode.getExpirationDate() != null) {
            this.expired = discountCode.getExpirationDate().isBefore(LocalDate.now());
        }
    }
}
