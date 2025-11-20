package com.example.ecommerce_be.dto;

import lombok.Data;

@Data
public class UserDTO {
    private Long id;
    private String username;
    private String email;
    private String phone;
    private String address;
    private Boolean status;
    private String fullName;
}