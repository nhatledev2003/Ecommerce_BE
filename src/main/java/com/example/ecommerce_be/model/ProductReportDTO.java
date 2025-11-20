package com.example.ecommerce_be.model;

public class ProductReportDTO {
    private Long productId;
    private String productName;
    private Integer haveSold;
    private Double totalRevenue;

    public ProductReportDTO(Long productId, String productName, Integer haveSold, Double totalRevenue) {
        this.productId = productId;
        this.productName = productName;
        this.haveSold = haveSold;
        this.totalRevenue = totalRevenue;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public Integer getHaveSold() {
        return haveSold;
    }

    public void setHaveSold(Integer haveSold) {
        this.haveSold = haveSold;
    }

    public Double getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(Double totalRevenue) {
        this.totalRevenue = totalRevenue;
    }
}
