package com.example.ecommerce_be.controller;

import com.example.ecommerce_be.model.UserDiscount;
import com.example.ecommerce_be.repository.UserDiscountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/user-discounts")
public class UserDiscountController {

    @Autowired
    private UserDiscountRepository userDiscountRepository;

    @GetMapping("/{userId}")
    public List<UserDiscount> getDiscountsForUser(@PathVariable Long userId) {
        return userDiscountRepository.findByUserId(userId);
    }
}