package com.example.ecommerce_be.controller;

import com.example.ecommerce_be.dto.CartDTO;
import com.example.ecommerce_be.model.Cart;
import com.example.ecommerce_be.service.CartService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/service/carts")
public class CartController {
    @Autowired
    private CartService cartService;

    @GetMapping
    public ResponseEntity<Cart> getCart(HttpServletRequest request) {
        HttpSession httpSession = request.getSession(false);
        long userId = (long) httpSession.getAttribute("userId");
        return ResponseEntity.ok(cartService.getCartByUserId(userId));
    }

    @DeleteMapping
    public ResponseEntity<Cart> clearCart(HttpServletRequest request) {
        HttpSession httpSession = request.getSession(false);
        long userId = (long) httpSession.getAttribute("userId");
        return ResponseEntity.ok(cartService.clearCart(userId));
    }

    @PostMapping("/cart_detail")
    public ResponseEntity<Cart> addToCart(HttpServletRequest request, @RequestBody CartDTO cartDTO) {

            HttpSession httpSession = request.getSession(false);
        long userId = (long) httpSession.getAttribute("userId");
        return ResponseEntity.ok(cartService.addToCart(cartDTO, userId));
    }

    @PutMapping("/cart_detail")
    public ResponseEntity<Cart> updateCartItem(HttpServletRequest request, @RequestBody CartDTO cartDTO) {
        HttpSession httpSession = request.getSession(false);
        long userId = (long) httpSession.getAttribute("userId");
        return ResponseEntity.ok(cartService.updateCartItemQuantity(userId, cartDTO));
    }

    @DeleteMapping("/cart_detail/{id}")
    public ResponseEntity<?> removeCartItem(@PathVariable int id) {
        cartService.removeCartItem(id);

        Map<String, String> res = new HashMap<>();
        res.put("status", "success");
        res.put("message", "Delete cart item successfully!");
        return ResponseEntity.status(200).body(res);
    }
}