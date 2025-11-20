package com.example.ecommerce_be.controller;

import com.example.ecommerce_be.model.DiscountCode;
import com.example.ecommerce_be.repository.DiscountCodeRepository;
import com.example.ecommerce_be.service.DiscountCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/discount-codes")

public class AdminDiscountCodeController {
    @Autowired
    private DiscountCodeRepository discountCodeRepository;
    @Autowired
    private DiscountCodeService discountCodeService;

    @PostMapping
    public ResponseEntity<DiscountCode> createDiscountCode(@RequestBody DiscountCode discountCode) {
        DiscountCode created = discountCodeService.createDiscountCode(discountCode);
        return ResponseEntity.ok(created);
    }
    @GetMapping("/generate-code")
    public ResponseEntity<String> generateCode() {
        String code = discountCodeService.generateCode();
        return ResponseEntity.ok(code);
    }

    @GetMapping
    public ResponseEntity<List<DiscountCode>> getAllDiscountCodes() {
        List<DiscountCode> discountCodes = discountCodeService.getAllDiscountCodes();
        return ResponseEntity.ok(discountCodes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DiscountCode> getDiscountCodeById(@PathVariable Long id) {
        return discountCodeService.getDiscountCodeById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<DiscountCode> getDiscountCodeByCode(@PathVariable String code) {
        return discountCodeService.getDiscountCodeByCode(code)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<DiscountCode> updateDiscountCode(@PathVariable Long id, @RequestBody DiscountCode discountCode) {
        DiscountCode updated = discountCodeService.updateDiscountCode(id, discountCode);
        return ResponseEntity.ok(updated);
    }
    @PutMapping("/{id}/expiration-date")
    public String updateExpirationDate(
            @PathVariable Long id,
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        Optional<DiscountCode> optional = discountCodeRepository.findById(id);
        if (optional.isEmpty()) {
            return "Discount code not found.";
        }

        DiscountCode discountCode = optional.get();
        discountCode.setExpirationDate(date);
        discountCodeRepository.save(discountCode);

        return "Expiration date updated to " + date.toString();
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDiscountCode(@PathVariable Long id) {
        discountCodeService.deleteDiscountCode(id);
        return ResponseEntity.noContent().build();
    }


}