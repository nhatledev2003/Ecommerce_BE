package com.example.ecommerce_be.controller;

import com.example.ecommerce_be.model.Cart;
import com.example.ecommerce_be.model.DiscountCode;
import com.example.ecommerce_be.repository.CartRepository;
import com.example.ecommerce_be.repository.DiscountCodeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Controller
public class DiscountWebSocketController {

    @Autowired
    private DiscountCodeRepository discountCodeRepository;

    @Autowired
    private CartRepository cartRepository;

    @MessageMapping("/apply-discount")
    @SendTo("/topic/discount")
    public Map<String, Object> applyDiscountCode(Map<String, String> payload) {
        String code = payload.get("code");
        long userId = Long.parseLong(payload.get("userId"));

        Map<String, Object> response = new HashMap<>();
        Cart cart = cartRepository.findByUserIdWithDetails(userId)
                .orElseThrow(() -> new RuntimeException("Cart not found"));
        double originalPrice = cart.getCartDetails()
                .stream()
                .mapToDouble(cd -> cd.getQuantity() * cd.getProduct().getPrice())
                .sum();

        response.put("originalPrice", originalPrice);

        if (code == null || code.isEmpty()) {
            cart.setDiscountCode(null);
            cartRepository.save(cart);
            response.put("discountedPrice", originalPrice);
            response.put("message", "No discount code applied.");
            return response;
        }

        return discountCodeRepository.findByCode(code)
                .map(discount -> {
                    // Kiểm tra hết hạn
                    if (discount.isExpired() ||
                            (discount.getExpirationDate() != null && discount.getExpirationDate().isBefore(LocalDate.now()))) {
                        cart.setDiscountCode(null);
                        cartRepository.save(cart);
                        response.put("discountedPrice", originalPrice);
                        response.put("message", "Discount code is expired.");
                        return response;
                    }

                    double discountAmount = originalPrice * (discount.getPercentage() / 100.0);
                    double discounted = originalPrice - discountAmount;
                    cart.setDiscountCode(code);
                    cartRepository.save(cart);
                    response.put("discountedPrice", discounted);
                    response.put("message", "Discount code applied: -" + discount.getPercentage() + "%");
                    return response;
                })
                .orElseGet(() -> {
                    cart.setDiscountCode(null);
                    cartRepository.save(cart);
                    response.put("discountedPrice", originalPrice);
                    response.put("message", "Invalid discount code.");
                    return response;
                });
    }
}
