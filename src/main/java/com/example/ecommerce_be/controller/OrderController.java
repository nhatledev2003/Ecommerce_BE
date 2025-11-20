package com.example.ecommerce_be.controller;


import com.example.ecommerce_be.dto.OrderDTO;
import com.example.ecommerce_be.model.EOrderStatus;
import com.example.ecommerce_be.model.Order;
import com.example.ecommerce_be.model.OrderDetail;
import com.example.ecommerce_be.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/service/orders")
public class OrderController {
    @Autowired
    private OrderService orderService;

    @GetMapping
    public List<Order> getAllOrders() {
        return orderService.getAllOrders();
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<Order> getOrderById(@PathVariable int orderId) {
        return ResponseEntity.ok(orderService.getOrderById(orderId));
    }



    @GetMapping("/detail/{orderId}")
    public ResponseEntity<List<OrderDetail>> getOrderDetailByOrderId(@PathVariable int orderId) {
        return ResponseEntity.ok(orderService.getOrderDetailByOrderId(orderId));
    }

    @GetMapping("/user")
    public ResponseEntity<List<Order>> getOwnOrder(HttpServletRequest request) {
        HttpSession httpSession= request.getSession(false);
        long userId = (long) httpSession.getAttribute("userId");
        return ResponseEntity.ok(orderService.getOrdersByUserId(userId));
    }

    @GetMapping("/user/{status}")
    public ResponseEntity<List<Order>> getOwnOrdersByStatus(
            HttpSession httpSession, @PathVariable EOrderStatus status) {
        long userId = (long) httpSession.getAttribute("userId");
        return ResponseEntity.ok(orderService.getOrdersByUserIdAndStatus(userId, status));
    }

    @GetMapping("/user/cancel/{orderId}")
    public ResponseEntity<Order> cancelOwnOrder(@PathVariable int orderId) {
        return ResponseEntity.ok(orderService.cancelOrder(orderId));
    }

    @PostMapping("/checkout")
    public ResponseEntity<?> checkoutOrder(@RequestBody OrderDTO orderDTO, HttpServletRequest request) {
        HttpSession httpSession= request.getSession(false);
        long userId = (long) httpSession.getAttribute("userId");
        try {

            long returnedID = orderService.checkoutOrder(orderDTO, userId);
            System.out.println(returnedID);
            Map<String, String> res = new HashMap<>();
            res.put("status", "success");
            res.put("orderId", String.valueOf(returnedID));
            res.put("message", "Checkout successfully!");
            return ResponseEntity.status(200).body(res);
        } catch (RuntimeException e) {
            Map<String, String> res = new HashMap<>();
            res.put("status", "error");
            res.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(res);
        }

    }
}