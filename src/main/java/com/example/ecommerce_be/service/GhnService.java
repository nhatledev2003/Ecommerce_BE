package com.example.ecommerce_be.service;

import com.example.ecommerce_be.model.*;
import com.example.ecommerce_be.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class GhnService {
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private  RestTemplate restTemplate;

    @Value("${ghn.api.url}")
    private String apiUrl;

    @Value("${ghn.shop.id}")
    private String shopId;

    @Value("${ghn.token}")
    private String token;

    public String getOrderStatus(String orderCode,long orderId ) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Token", token);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found!"));
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("order_code", orderCode);

        HttpEntity<Map<String, String>> entity = new HttpEntity<>(requestBody, headers);

        // Use generic Map to avoid creating model classes
        Map<String, Object> response = restTemplate.postForObject(
                apiUrl + "/shiip/public-api/v2/shipping-order/detail",
                entity,
                Map.class
        );

        if (response != null && response.get("code").equals(200) && response.get("data") != null) {
            Map<String, Object> data = (Map<String, Object>) response.get("data");
            order.setGhnStatus((String) data.get("status"));
            order.setGhnOrderCode(orderCode);
            order.setPaymentMethod("GHN");
            orderRepository.save(order);
            return (String) data.get("status");
        } else {
            throw new RuntimeException("Failed to get order status");
        }
    }

    public String extractOrderCode(String message) {

        if (message.contains("Mã đơn hàng:")) {
            String code = message.substring(message.indexOf("Mã đơn hàng:") + "Mã đơn hàng:".length()).trim();


            if (code.endsWith(")")) {
                code = code.substring(0, code.length() - 1);
            }

            return code;
        }

        return null;
    }
    public String createOrder(long orderId) {

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("ShopId", shopId);
        headers.set("Token", token);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found!"));
        GhnCreateOrderRequest request = new GhnCreateOrderRequest();
        request.setToName(order.getReceiverName());
        request.setToPhone(order.getReceiverPhone());
        request.setToAddress(order.getReceiverAddress());
        request.setCodAmount((int)order.getTotalPrice());
        request.setInsuranceValue((int)order.getTotalPrice());
        List<GhnItem> listItems = new ArrayList<>();
        GhnItem item = new GhnItem();
        GhnCategory category = new GhnCategory();

        for(OrderDetail i : order.getOrderDetails()) {

            item.setName(i.getProduct().getName());
            item.setCode(i.getProduct().getId()+i.getProduct().getName());
            item.setQuantity(i.getQuantity());
            item.setPrice(i.getProduct().getPrice().intValue());
            category.setLevel1(i.getProduct().getCategoryId().toString());
            item.setCategory(category);
            listItems.add(item);
        }
        System.out.println("list"+ listItems);
        request.setItems(listItems);
        HttpEntity<GhnCreateOrderRequest> entity = new HttpEntity<>(request, headers);

        GhnCreateOrderResponse response = restTemplate.postForObject(
                apiUrl + "/shiip/public-api/v2/shipping-order/create",
                entity,
                GhnCreateOrderResponse.class
        );

        if (response != null && response.getCode() == 200) {
            order.setGhnStatus("ready to pick");
            order.setGhnOrderCode(extractOrderCode(response.toString()));
            orderRepository.save(order);
            return response.getMessageDisplay();
        } else {
            throw new RuntimeException("Failed to create order: " +
                    (response != null ? response.getMessage() : "No response"));
        }
    }
    public String createOrder2(Order order) {

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("ShopId", shopId);
        headers.set("Token", token);

        GhnCreateOrderRequest request = new GhnCreateOrderRequest();
        request.setToName(order.getReceiverName());
        request.setToPhone(order.getReceiverPhone());
        request.setToAddress(order.getReceiverAddress());
        request.setCodAmount((int)order.getTotalPrice());
        request.setInsuranceValue((int)order.getTotalPrice());
        List<GhnItem> listItems = new ArrayList<>();
        GhnItem item = new GhnItem();
        GhnCategory category = new GhnCategory();

        for(OrderDetail i : order.getOrderDetails()) {

            item.setName(i.getProduct().getName());
            item.setCode(i.getProduct().getId()+i.getProduct().getName());
            item.setQuantity(i.getQuantity());
            item.setPrice(i.getProduct().getPrice().intValue());
            category.setLevel1(i.getProduct().getCategoryId().toString());
            item.setCategory(category);
            listItems.add(item);
        }
        System.out.println("list"+ listItems);
        request.setItems(listItems);
        HttpEntity<GhnCreateOrderRequest> entity = new HttpEntity<>(request, headers);

        GhnCreateOrderResponse response = restTemplate.postForObject(
                apiUrl + "/shiip/public-api/v2/shipping-order/create",
                entity,
                GhnCreateOrderResponse.class
        );

        if (response != null && response.getCode() == 200) {
            order.setGhnStatus("ready to pick");
            order.setGhnOrderCode(extractOrderCode(response.toString()));
            orderRepository.save(order);
            return response.getMessageDisplay();
        } else {
            throw new RuntimeException("Failed to create order: " +
                    (response != null ? response.getMessage() : "No response"));
        }
    }
}