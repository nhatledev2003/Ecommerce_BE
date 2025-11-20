package com.example.ecommerce_be.repository;

import com.example.ecommerce_be.model.UserDiscount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserDiscountRepository extends JpaRepository<UserDiscount, Long> {
    List<UserDiscount> findByUserId(Long userId);
}