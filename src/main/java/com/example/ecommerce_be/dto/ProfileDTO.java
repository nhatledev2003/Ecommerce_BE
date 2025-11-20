package com.example.ecommerce_be.dto;
import lombok.Data;

@Data
public class ProfileDTO {
    private String username;
    private String email;
    private String phone;
    private String address;
    private String fullName;
}
