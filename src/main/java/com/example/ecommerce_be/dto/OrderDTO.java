package com.example.ecommerce_be.dto;
import lombok.Data;

@Data
public class OrderDTO {
    private String receiverName;
    private String receiverAddress;
    private String receiverPhone;
    private String discountCode;
}