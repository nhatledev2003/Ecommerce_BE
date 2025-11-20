package com.example.ecommerce_be.controller;

import com.example.ecommerce_be.dto.OrderDTO;
import com.example.ecommerce_be.model.GhnCreateOrderRequest;
import com.example.ecommerce_be.model.Order;
import com.example.ecommerce_be.model.OrderDetail;
import com.example.ecommerce_be.repository.OrderDetailRepository;
import com.example.ecommerce_be.repository.OrderRepository;
import com.example.ecommerce_be.service.GhnService;
import com.example.ecommerce_be.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.management.Query;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/shipping")
public class ShippingController {
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private  GhnService ghnService;
    @Autowired
    private OrderService orderService;
    @Autowired
    private OrderDetailRepository orderDetailRepository;

    @PostMapping("/ghn/create-order")
    public ResponseEntity<String> createGhnOrder(@RequestBody OrderDTO orderDTO, HttpServletRequest request) {

        try {
            HttpSession httpSession= request.getSession(false);
            long userId = (long) httpSession.getAttribute("userId");
            Order order = orderService.checkoutOrder2(orderDTO,userId);
            System.out.println(order);

            List<OrderDetail> details = orderDetailRepository.findByOrderId(order.getId());
            order.getOrderDetails().clear();
            order.getOrderDetails().addAll(details);

            order= orderRepository.save(order);
            String ghn_message = ghnService.createOrder2(order);
            return ResponseEntity.ok(ghn_message);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("message", "Cannot checkout").toString());
        } }
    @GetMapping("/status/{orderId}")
    public ResponseEntity<String> getOrderStatus( @PathVariable long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        String status = ghnService.getOrderStatus(order.getGhnOrderCode(), orderId);
        return ResponseEntity.ok("Your order status: " + status);
    }
}