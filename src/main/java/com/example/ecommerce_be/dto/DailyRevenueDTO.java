package com.example.ecommerce_be.dto;
public class DailyRevenueDTO {
    private int day;
    private int month;
    private int year;
    private double totalRevenue;

    public DailyRevenueDTO(int day, int month, int year, double totalRevenue) {
        this.day = day;
        this.month = month;
        this.year = year;
        this.totalRevenue = totalRevenue;
    }


    public int getDay() {
        return day;
    }

    public void setDay(int day) {
        this.day = day;
    }

    public int getMonth() {
        return month;
    }

    public void setMonth(int month) {
        this.month = month;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public double getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(double totalRevenue) {
        this.totalRevenue = totalRevenue;
    }
}