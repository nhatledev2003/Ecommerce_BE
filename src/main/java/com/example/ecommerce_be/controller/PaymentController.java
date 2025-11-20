package com.example.ecommerce_be.controller;

import com.example.ecommerce_be.dto.LoginRequest;
import com.example.ecommerce_be.dto.OrderDTO;
import com.example.ecommerce_be.model.MomoCheckStatusRequest;
import com.example.ecommerce_be.model.Order;
import com.example.ecommerce_be.repository.OrderRepository;
import com.example.ecommerce_be.service.GhnService;
import com.example.ecommerce_be.service.MomoPaymentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final MomoPaymentService momoPaymentService;
    private final OrderRepository orderRepository;
    private final GhnService ghnService ;

    @Autowired
    public PaymentController(MomoPaymentService momoPaymentService, OrderRepository orderRepository, GhnService ghnService) {
        this.momoPaymentService = momoPaymentService;
        this.orderRepository = orderRepository;
        this.ghnService = ghnService;
    }
    @PostMapping("/momo")
    public ResponseEntity<?> createMomoPayment(@RequestBody OrderDTO orderDTO, HttpServletRequest request) {
        HttpSession httpSession= request.getSession(false);
        long userId = (long) httpSession.getAttribute("userId");
        try {
            Map<String, Object> response = momoPaymentService.createPayment2(orderDTO,userId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("message", "Cannot take momo"));
        }
    }
    @PostMapping("/call-back")
    public ResponseEntity<String> handleMoMoCallback(@RequestBody Map<String, Object> callbackData) {
        try {
        String fullOrderId = (String) callbackData.get("orderId"); // VD: "165MOMO1749185980769"
        int resultCode = (int) callbackData.get("resultCode");

        // 👉 Tách lấy orderId thật (số trước chữ MOMO)
        String extractedOrderIdStr = fullOrderId.split("MOMO")[0];
        long extractedOrderId = Long.parseLong(extractedOrderIdStr);

        System.out.println("Received callback for original order ID: " + extractedOrderId);

        Order order = orderRepository.findById(extractedOrderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        switch (resultCode) {
            case 0:
                order.setPstatus("Success");
                break;
            case 1006:
                order.setPstatus("Cancel");
                break;
            default:
                order.setPstatus("Failed");
                break;
        }

        orderRepository.save(order);
        return ResponseEntity.ok("Callback processed");

    } catch (Exception e) {
        e.printStackTrace();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error processing callback");
    }
    }
    @PostMapping("/momo/{orderId}")
    public ResponseEntity<?> createMomoPayment(@PathVariable Long orderId) {

        try {
            Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new RuntimeException("Order not found"));
            System.out.println(orderId);
            Map<String, Object> response = momoPaymentService.createPayment(order);
            response.put("id", orderId);
            System.out.println(orderId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("message", "Cannot take momo"));
        }
    }
    @PostMapping("/momo/check/{orderId}")
    public String checkMomoPayment(@PathVariable Long orderId) {
        return momoPaymentService.checkStatus(orderId);
    }
    
}