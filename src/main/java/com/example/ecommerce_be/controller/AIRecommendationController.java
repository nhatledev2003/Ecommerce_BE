package com.example.ecommerce_be.controller;

import com.example.ecommerce_be.model.Product;
import com.example.ecommerce_be.service.RecommendationClusterService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommendation")
@RequiredArgsConstructor
public class AIRecommendationController {

    @Autowired

    private  RecommendationClusterService recommendationClusterService;



        @GetMapping("/{productId}")
        public ResponseEntity<List<Product>> getRecommendations(@PathVariable Long productId) {
            List<Product> recommendations = recommendationClusterService.getRecommendations(productId);
            return ResponseEntity.ok(recommendations);
        }

        @PostMapping("/rebuild")
        public ResponseEntity<String> rebuildClusters() {
            recommendationClusterService.rebuild();
            return ResponseEntity.ok("Recommendation system rebuilt successfully.");
        }
    }

