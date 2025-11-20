package com.example.ecommerce_be.service;

import com.example.ecommerce_be.dto.OrderDTO;
import com.example.ecommerce_be.model.*;
import com.example.ecommerce_be.repository.OrderDetailRepository;
import com.example.ecommerce_be.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class MomoPaymentService {
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private EmailPaymentService emailPaymentService;
    @Autowired
    private OrderService orderService;
    @Autowired
    private GhnService ghnService;
    @Autowired
    private OrderDetailRepository orderDetailRepository;
    @Value("${momo.api.accessKey}")
    private String accessKey;

    @Value("${momo.api.secretKey}")
    private String secretKey;

    @Value("${momo.api.base.url}")
    private String baseUrl;
    private final MomoPaymentRequest momoRequest = new MomoPaymentRequest();
    private final RestTemplate restTemplate;

    public MomoPaymentService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }


public Map<String, Object> createPayment(Order order) {
    try {
        String orderInfo = "pay with MoMo";
        String redirectUrl = "https://bakishop-one.vercel.app";
//        String redirectUrl = "http://localhost:5000/";
        String ipnUrl = "https://fashion-web-9s7i.onrender.com/api/payments/call-back";
        String requestType = "payWithMethod";

        // Convert to long before multiplication to avoid precision issues
        long amount = Math.round(order.getTotalPrice() * 25450);

        String orderId = order.getId() +  "MOMO" + System.currentTimeMillis();
        String requestId = orderId;
        String extraData = "";
        String orderGroupId = "";
        boolean autoCapture = true;
        String lang = "vi";

        System.out.println("Amount: " + amount);
        System.out.println("OrderId: " + orderId);

        // Create raw signature - use accessKey from application properties, not hardcoded
        String rawSignature = "accessKey=" + accessKey +
                "&amount=" + amount +
                "&extraData=" + extraData +
                "&ipnUrl=" + ipnUrl +
                "&orderId=" + orderId +
                "&orderInfo=" + orderInfo +
                "&partnerCode=" + "MOMO" +  // Use variable, not hardcoded "MOMO"
                "&redirectUrl=" + redirectUrl +
                "&requestId=" + requestId +
                "&requestType=" + requestType;

        System.out.println("Raw signature: " + rawSignature);


        String signature = generateSignature(rawSignature);
        System.out.println("Signature: " + signature);


        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("partnerCode", "MOMO");
        requestBody.put("partnerName", "Test");
        requestBody.put("storeId", "MomoTestStore");
        requestBody.put("requestId", requestId);
        requestBody.put("amount", amount);
        requestBody.put("orderId", orderId);
        requestBody.put("orderInfo", orderInfo);
        requestBody.put("redirectUrl", redirectUrl);
        requestBody.put("ipnUrl", ipnUrl);
        requestBody.put("lang", lang);
        requestBody.put("requestType", requestType);
        requestBody.put("autoCapture", autoCapture);
        requestBody.put("extraData", extraData);
        requestBody.put("orderGroupId", orderGroupId);
        requestBody.put("signature", signature);


        System.out.println("Request body: " + requestBody);


        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);


        System.out.println("Sending request to: " + baseUrl);

        try {
            ResponseEntity<Map> response = restTemplate.exchange(baseUrl, HttpMethod.POST, request, Map.class);
            order.setTransactionId(orderId);
            order.setPstatus("Pending");
            order.setPaymentMethod("MOMO");
            orderRepository.save(order);
            emailPaymentService.sendPaymentNotification(
                    order.getUser().getEmail(),
                    orderId,
                    amount,
                    "VND"
            );

            System.out.println("Response status: " + response.getStatusCode());
            System.out.println("Response body: " + response.getBody());
            return response.getBody();
        } catch (Exception e) {
            System.out.println("Exception when calling MoMo API: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }

    } catch (Exception e) {
        System.out.println("General exception: " + e.getMessage());
        e.printStackTrace();
        throw new RuntimeException("Failed to process MoMo payment: " + e.getMessage(), e);
    }
}
    public Map<String, Object> createPayment2(OrderDTO orderDTO,long userId) {
        try {
            Order order = orderService.checkoutOrder2(orderDTO,userId);
            System.out.println(order);

            List<OrderDetail> details = orderDetailRepository.findByOrderId(order.getId());
            order.getOrderDetails().clear();
            order.getOrderDetails().addAll(details);

            order= orderRepository.save(order);
            String ghn_message = ghnService.createOrder2(order);
            System.out.println(ghn_message);

            String orderInfo = "pay with MoMo";
            String redirectUrl = "https://bakishop-one.vercel.app";
//        String redirectUrl = "http://localhost:5000/";
            String ipnUrl = "https://fashion-web-9s7i.onrender.com/api/payments/call-back";
            String requestType = "payWithMethod";

            // Convert to long before multiplication to avoid precision issues
            long amount = Math.round(order.getTotalPrice() * 25450);

            String orderId = order.getId() +  "MOMO" + System.currentTimeMillis();
            String requestId = orderId;
            String extraData = "";
            String orderGroupId = "";
            boolean autoCapture = true;
            String lang = "vi";

            System.out.println("Amount: " + amount);
            System.out.println("OrderId: " + orderId);

            // Create raw signature - use accessKey from application properties, not hardcoded
            String rawSignature = "accessKey=" + accessKey +
                    "&amount=" + amount +
                    "&extraData=" + extraData +
                    "&ipnUrl=" + ipnUrl +
                    "&orderId=" + orderId +
                    "&orderInfo=" + orderInfo +
                    "&partnerCode=" + "MOMO" +  // Use variable, not hardcoded "MOMO"
                    "&redirectUrl=" + redirectUrl +
                    "&requestId=" + requestId +
                    "&requestType=" + requestType;

            System.out.println("Raw signature: " + rawSignature);


            String signature = generateSignature(rawSignature);
            System.out.println("Signature: " + signature);


            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("partnerCode", "MOMO");
            requestBody.put("partnerName", "Test");
            requestBody.put("storeId", "MomoTestStore");
            requestBody.put("requestId", requestId);
            requestBody.put("amount", amount);
            requestBody.put("orderId", orderId);
            requestBody.put("orderInfo", orderInfo);
            requestBody.put("redirectUrl", redirectUrl);
            requestBody.put("ipnUrl", ipnUrl);
            requestBody.put("lang", lang);
            requestBody.put("requestType", requestType);
            requestBody.put("autoCapture", autoCapture);
            requestBody.put("extraData", extraData);
            requestBody.put("orderGroupId", orderGroupId);
            requestBody.put("signature", signature);


            System.out.println("Request body: " + requestBody);


            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);


            System.out.println("Sending request to: " + baseUrl);

            try {
                ResponseEntity<Map> response = restTemplate.exchange(baseUrl, HttpMethod.POST, request, Map.class);
                order.setTransactionId(orderId);
                order.setPstatus("Pending");
                order.setPaymentMethod("MOMO");
                orderRepository.save(order);
                emailPaymentService.sendPaymentNotification(
                        order.getUser().getEmail(),
                        orderId,
                        amount,
                        "VND"
                );

                System.out.println("Response status: " + response.getStatusCode());
                System.out.println("Response body: " + response.getBody());

                return response.getBody();
            } catch (Exception e) {
                System.out.println("Exception when calling MoMo API: " + e.getMessage());
                e.printStackTrace();
                throw e;
            }

        } catch (Exception e) {
            System.out.println("General exception: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to process MoMo payment: " + e.getMessage(), e);
        }
    }
    public String checkStatus(long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found!"));
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("partnerCode", "MOMO");
        requestBody.put("orderId", order.getTransactionId());
        requestBody.put("lang", "vi");
        requestBody.put("requestId",  order.getTransactionId());
        requestBody.put("signature", generateSignature("accessKey="+accessKey+"&orderId="+order.getTransactionId()+"&partnerCode="+requestBody.get("partnerCode")+"&requestId="+order.getTransactionId()));
        HttpEntity<Map<String, String>> entity = new HttpEntity<>(requestBody, headers);

        Map<String, Object> response = restTemplate.postForObject(
                "https://test-payment.momo.vn/v2/gateway/api/query",
                entity,
                Map.class
        );
        // Update the order with the payment status and transaction ID
        if (response != null  ) {


            switch ((int)response.get("resultCode")) {
                case 1006 :
                    order.setPstatus("Cancel");
                    break;
                case 0 :
                    order.setPstatus("Success");
                    break;
                default:
                    order.setPstatus("Pending");
                    break;
            }
            orderRepository.save(order);

        }
        return response.toString();
    }
    private String generateSignature(String rawData) {
        try {
            SecretKeySpec secretKeySpec = new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(secretKeySpec);
            byte[] hash = mac.doFinal(rawData.getBytes(StandardCharsets.UTF_8));

            // Convert byte array to HEX string
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                hexString.append(String.format("%02x", b));
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException("Error while calculating HMAC_SHA256", e);
        }
    }
}