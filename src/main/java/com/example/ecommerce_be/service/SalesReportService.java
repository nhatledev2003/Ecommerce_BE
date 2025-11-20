package com.example.ecommerce_be.service;

import com.example.ecommerce_be.dto.DailyRevenueDTO;
import com.example.ecommerce_be.model.*;
import com.example.ecommerce_be.repository.OrderDetailRepository;
import com.example.ecommerce_be.repository.OrderRepository;
import com.example.ecommerce_be.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.stream.Collectors;
@Service
public class SalesReportService {
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private OrderDetailRepository orderDetailRepository;
    @Autowired
    private OrderRepository orderRepository;
    public List<ProductReportDTO> getProductSalesReport() {
        List<Product> products = productRepository.findAll();

        List<ProductReportDTO> report = new ArrayList<>();

        for (Product product : products) {
            int totalSold = product.getOrderDetails()
                    .stream()
                    .mapToInt(OrderDetail::getQuantity)
                    .sum();

            double totalRevenue = product.getOrderDetails()
                    .stream()
                    .mapToDouble(od -> od.getQuantity() * od.getPrice())
                    .sum();

            // Set and save haveSold
            product.setHaveSold(totalSold);
            productRepository.save(product); // or batch save later

            // Prepare DTO
            report.add(new ProductReportDTO(
                    product.getId(),
                    product.getName(),
                    totalSold,
                    totalRevenue
            ));
        }

        return report;
    }

    public List<ProductReportDTO> getMonthlySalesReport(int year, int month) {
        List<Product> products = productRepository.findAll();
        List<ProductReportDTO> report = new ArrayList<>();

        for (Product product : products) {
            List<OrderDetail> filteredDetails = product.getOrderDetails().stream()
                    .filter(od -> {
                        Order order = od.getOrder();
                        if (order == null || order.getCreateAt() == null || order.getPstatus() == null) return false;

                        // Only include orders paid in the selected month
                        return order.getPstatus().equalsIgnoreCase("Success") &&
                                order.getCreateAt().getYear() == year &&
                                order.getCreateAt().getMonthValue() == month;
                    })
                    .toList();

            int totalSold = filteredDetails.stream()
                    .mapToInt(OrderDetail::getQuantity)
                    .sum();

            double totalRevenue = filteredDetails.stream()
                    .mapToDouble(od -> od.getQuantity() * od.getPrice())
                    .sum();

            if (totalSold > 0) { // Optional: only include products that were sold
                report.add(new ProductReportDTO(
                        product.getId(),
                        product.getName(),
                        totalSold,
                        totalRevenue
                ));
            }
        }

        return report;
    }
    public List<MonthlyRevenueDTO> getMonthlyRevenueByYear(int year) {
        List<MonthlyRevenueDTO> results = new ArrayList<>();


        List<OrderDetail> paidOrderDetails = orderDetailRepository.findAll().stream()
                .filter(od -> {
                    Order order = od.getOrder();
                    return order != null &&
                            order.getPstatus() != null &&
                            order.getPstatus().equalsIgnoreCase("Success") &&
                            order.getCreateAt() != null &&
                            order.getCreateAt().getYear() == year;
                })
                .toList();


        int maxMonth = paidOrderDetails.stream()
                .mapToInt(od -> od.getOrder().getCreateAt().getMonthValue())
                .max()
                .orElse(0); // 0 means no data

        for (int month = 1; month <= maxMonth; month++) {
            int finalMonth = month;
            double totalRevenue = paidOrderDetails.stream()
                    .filter(od -> od.getOrder().getCreateAt().getMonthValue() == finalMonth)
                    .mapToDouble(od -> od.getQuantity() * od.getPrice())
                    .sum();

            results.add(new MonthlyRevenueDTO(month, year, totalRevenue));
        }

        return results;
    }
    public List<DailyRevenueDTO> getDailyRevenue(int year, int month) {
        List<DailyRevenueDTO> results = new ArrayList<>();


        List<OrderDetail> paidOrderDetails = orderDetailRepository.findAll().stream()
                .filter(od -> {
                    Order order = od.getOrder();
                    return order != null &&
                            order.getPstatus() != null &&
                            order.getPstatus().equalsIgnoreCase("Success") &&
                            order.getCreateAt() != null &&
                            order.getCreateAt().getYear() == year &&
                            order.getCreateAt().getMonthValue() == month;
                })
                .toList();

        int maxDay = paidOrderDetails.stream()
                .mapToInt(od -> od.getOrder().getCreateAt().getDayOfMonth())
                .max()
                .orElse(0);

        for (int day = 1; day <= maxDay; day++) {
            int finalDay = day;
            double totalRevenue = paidOrderDetails.stream()
                    .filter(od -> od.getOrder().getCreateAt().getDayOfMonth() == finalDay)
                    .mapToDouble(od -> od.getQuantity() * od.getPrice())
                    .sum();
            results.add(new DailyRevenueDTO(day, month, year, totalRevenue));
        }

        return results;
    }
    public Map<String, Object> getRevenueStats() {
        LocalDate now = LocalDate.now();
        LocalDate firstDayThisMonth = now.withDayOfMonth(1);
        LocalDate firstDayLastMonth = now.minusMonths(1).withDayOfMonth(1);
        LocalDate lastDayLastMonth = firstDayThisMonth.minusDays(1);

        BiFunction<String, List<Order>, Integer> calculateRevenue = (method, orders) ->
                orders.stream()
                        .filter(o -> method.equalsIgnoreCase(o.getPaymentMethod()))
                        .flatMap(o -> o.getOrderDetails().stream())
                        .mapToInt(detail -> (int) (detail.getPrice() * detail.getQuantity()))
                        .sum();

        List<Order> allPaid = orderRepository.findByPstatus("Success");

        List<Order> thisMonthOrders = allPaid.stream()
                .filter(o -> !o.getCreateAt().isBefore(firstDayThisMonth.atStartOfDay()))
                .collect(Collectors.toList());

        List<Order> lastMonthOrders = allPaid.stream()
                .filter(o -> !o.getCreateAt().isBefore(firstDayLastMonth.atStartOfDay()) &&
                        !o.getCreateAt().isAfter(lastDayLastMonth.atStartOfDay()))
                .collect(Collectors.toList());

        int momoThis = calculateRevenue.apply("MOMO", thisMonthOrders);
        int momoLast = calculateRevenue.apply("MOMO", lastMonthOrders);
        int codThis = calculateRevenue.apply("COD", thisMonthOrders);
        int codLast = calculateRevenue.apply("COD", lastMonthOrders);

        int totalRevenueThis = thisMonthOrders.stream()
                .flatMap(o -> o.getOrderDetails().stream())
                .mapToInt(d -> (int) (d.getPrice() * d.getQuantity()))
                .sum();

        int totalRevenueLast = lastMonthOrders.stream()
                .flatMap(o -> o.getOrderDetails().stream())
                .mapToInt(d -> (int) (d.getPrice() * d.getQuantity()))
                .sum();

        double totalRevenuePercent = totalRevenueLast == 0 ? 0 :
                ((totalRevenueThis - totalRevenueLast) * 100.0 / totalRevenueLast);

        int quantityThis = thisMonthOrders.stream()
                .flatMap(o -> o.getOrderDetails().stream())
                .mapToInt(OrderDetail::getQuantity)
                .sum();

        int quantityLast = lastMonthOrders.stream()
                .flatMap(o -> o.getOrderDetails().stream())
                .mapToInt(OrderDetail::getQuantity)
                .sum();

        double quantityPercent = quantityLast == 0 ? 0 :
                ((quantityThis - quantityLast) * 100.0 / quantityLast);

        Map<String, Object> momoData = Map.of(
                "thisMonthRevenue", momoThis,
                "lastMonthRevenue", momoLast,
                "percentChange", Math.round(((momoThis - momoLast) * 100.0 / (momoLast == 0 ? 1 : momoLast)) * 100.0) / 100.0
        );

        Map<String, Object> codData = Map.of(
                "thisMonthRevenue", codThis,
                "lastMonthRevenue", codLast,
                "percentChange", Math.round(((codThis - codLast) * 100.0 / (codLast == 0 ? 1 : codLast)) * 100.0) / 100.0
        );

        Map<String, Object> totalRevenueData = Map.of(
                "thisMonthRevenue", totalRevenueThis,
                "lastMonthRevenue", totalRevenueLast,
                "percentChange", Math.round(totalRevenuePercent * 100.0) / 100.0
        );

        Map<String, Object> totalQuantityData = Map.of(
                "thisMonthQuantity", quantityThis,
                "lastMonthQuantity", quantityLast,
                "percentChange", Math.round(quantityPercent * 100.0) / 100.0
        );

        return Map.of(
                "MOMO", momoData,
                "COD", codData,
                "TotalRevenue", totalRevenueData,
                "TotalQuantitySold", totalQuantityData
        );
    }
}
