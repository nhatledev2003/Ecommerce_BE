package com.example.ecommerce_be.controller;

import com.example.ecommerce_be.model.Cart;
import com.example.ecommerce_be.model.DiscountCode;
import com.example.ecommerce_be.model.UserDiscount;
import com.example.ecommerce_be.repository.CartRepository;
import com.example.ecommerce_be.repository.DiscountCodeRepository;
import com.example.ecommerce_be.repository.UserDiscountRepository;
import com.example.ecommerce_be.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Controller
public class AdminDiscountWebSocketController {

    @Autowired
    private DiscountCodeRepository discountCodeRepository;

    @Autowired
    private CartRepository cartRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    @Autowired
    private UserDiscountRepository userDiscountRepository;

    @MessageMapping("/admin-assign-discount")
    public void assignDiscountToUser(Map<String, String> payload) {
        String code = payload.get("code");
        Long userId = Long.parseLong(payload.get("userId"));
        String userName = payload.get("userName");

        Map<String, Object> response = new HashMap<>();

        discountCodeRepository.findByCode(code).ifPresentOrElse(discount -> {
            boolean alreadyAssigned = userDiscountRepository
                    .findByUserId(userId)
                    .stream()
                    .anyMatch(ud -> ud.getDiscountCode().getCode().equalsIgnoreCase(code));

            if (alreadyAssigned) {
                System.out.println("Người dùng đã sở hữu mã giảm giá này rồi.");
                response.put("success", false);
                response.put("message", "Người dùng đã sở hữu mã giảm giá này rồi.");
            } else {
                boolean isExpired = discount.getExpirationDate() != null &&
                        discount.getExpirationDate().isBefore(LocalDate.now());

                UserDiscount userDiscount = new UserDiscount();
                userDiscount.setUserId(userId);
                userDiscount.setUserName(userName);
                userDiscount.setDiscountCode(discount);
                userDiscount.setExpired(isExpired);
                userDiscountRepository.save(userDiscount);
                System.out.println("Bạn đã được tặng mã giảm giá: " + code);
                response.put("success", true);
                response.put("message", "Bạn đã được tặng mã giảm giá: " + code);
                response.put("discountCode", code);
                response.put("percentage", discount.getPercentage());
                response.put("expired", isExpired);
            }
        }, () -> {
            System.out.println("Mã giảm giá không tồn tại.");
            response.put("success", false);
            response.put("message", "Mã giảm giá không tồn tại.");
        });

        messagingTemplate.convertAndSendToUser(
                userId.toString(),
                "/queue/discount-assigned",
                response
        );
    }
}
