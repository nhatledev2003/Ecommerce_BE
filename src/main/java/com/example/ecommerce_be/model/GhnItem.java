package com.example.ecommerce_be.model;

import lombok.Data;

@Data
public class GhnItem {
    private String name;
    private String code;
    private Integer quantity;
    private Integer price;
    private Integer length=1;
    private Integer width=1;
    private Integer height=1;
    private Integer weight=1;
    private GhnCategory category;
}
