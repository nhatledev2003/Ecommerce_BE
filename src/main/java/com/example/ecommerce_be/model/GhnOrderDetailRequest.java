package com.example.ecommerce_be.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class GhnOrderDetailRequest {
    @JsonProperty("order_code")
    private String orderCode;
}
