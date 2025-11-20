package com.example.ecommerce_be.dto;

import lombok.Data;

@Data
public class CartDTO {
    private int productId;
    private int quantity;
    private String size;
    private String color;
}