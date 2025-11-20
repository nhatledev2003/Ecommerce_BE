package com.example.ecommerce_be.controller;

import com.example.ecommerce_be.model.Notification;
import com.example.ecommerce_be.model.Product;
import com.example.ecommerce_be.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired
    private NotificationRepository notificationRepository;
    @GetMapping
    public ResponseEntity<Map<String, Object>> getProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {

        Pageable pageable =  PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        Page<Notification> productPage = notificationRepository.findAll(pageable);

        Map<String, Object> response = new HashMap<>();
        response.put("content", productPage.getContent());
        response.put("totalPages", productPage.getTotalPages());
        response.put("currentPage", productPage.getNumber());


        return ResponseEntity.ok(response);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNoti(@PathVariable Long id) {

        notificationRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{userId}")
    public List<Notification> getUserNotifications(@PathVariable Long userId) {
        return notificationRepository.findByUserIdOrderBySentAtDesc(userId);
    }

    @PostMapping("/mark-as-read/{notificationId}")
    public ResponseEntity<?> markAsRead(@PathVariable Long notificationId) {
        return notificationRepository.findById(notificationId)
                .map(n -> {
                    n.setStatus(Notification.Status.READ);
                    notificationRepository.save(n);
                    return ResponseEntity.ok("Marked as read");
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
