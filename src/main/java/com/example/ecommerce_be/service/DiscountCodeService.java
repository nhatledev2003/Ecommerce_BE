package com.example.ecommerce_be.service;

import com.example.ecommerce_be.model.DiscountCode;
import com.example.ecommerce_be.repository.DiscountCodeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class DiscountCodeService {

    @Autowired
    private DiscountCodeRepository discountCodeRepository;


    private static final Pattern CODE_PATTERN = Pattern.compile("^BAKI[A-Z0-9]{10}$");
    public String generateCode() {
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder sb = new StringBuilder("BAKI");
        for (int i = 0; i < 10; i++) {
            int index = (int) (Math.random() * characters.length());
            sb.append(characters.charAt(index));
        }

        // Ensure generated code is unique
        String generatedCode = sb.toString();
        while (discountCodeRepository.findByCode(generatedCode).isPresent()) {
            // regenerate if already exists
            return generateCode();
        }
        return generatedCode;
    }
    public DiscountCode createDiscountCode(DiscountCode discountCode) {
        validateDiscountCode(discountCode);
        if (discountCodeRepository.findByCode(discountCode.getCode()).isPresent()) {
            throw new RuntimeException("Discount code already exists!");
        }
        return discountCodeRepository.save(discountCode);
    }

    public List<DiscountCode> getAllDiscountCodes() {
        return discountCodeRepository.findAll();
    }

    public Optional<DiscountCode> getDiscountCodeById(Long id) {
        return discountCodeRepository.findById(id);
    }

    public Optional<DiscountCode> getDiscountCodeByCode(String code) {
        return discountCodeRepository.findByCode(code);
    }

    public DiscountCode updateDiscountCode(Long id, DiscountCode updatedDiscountCode) {
        DiscountCode existingDiscountCode = discountCodeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Discount code not found!"));

        validateDiscountCode(updatedDiscountCode);

        // Check if the new code is already taken by another discount code
        Optional<DiscountCode> existingCode = discountCodeRepository.findByCode(updatedDiscountCode.getCode());
        if (existingCode.isPresent() && !existingCode.get().getId().equals(id)) {
            throw new RuntimeException("Discount code already exists!");
        }

        existingDiscountCode.setCode(updatedDiscountCode.getCode());
        existingDiscountCode.setPercentage(updatedDiscountCode.getPercentage());
        return discountCodeRepository.save(existingDiscountCode);
    }

    public void deleteDiscountCode(Long id) {
        if (!discountCodeRepository.existsById(id)) {
            throw new RuntimeException("Discount code not found!");
        }
        discountCodeRepository.deleteById(id);
    }

    private void validateDiscountCode(DiscountCode discountCode) {
        if (discountCode.getCode() == null || !CODE_PATTERN.matcher(discountCode.getCode()).matches()) {
            throw new RuntimeException("Discount code must start with 'BAKI' followed by 10 uppercase letters or digits!");
        }
        if (discountCode.getPercentage() <= 0 || discountCode.getPercentage() > 100) {
            throw new RuntimeException("Percentage must be between 1 and 100!");
        }
    }
}