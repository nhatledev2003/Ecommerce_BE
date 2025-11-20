package com.example.ecommerce_be.controller;

import com.example.ecommerce_be.model.Product;
import com.example.ecommerce_be.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/service/products")
public class ProductController {
    @Autowired
    private ProductService productService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {

        Pageable pageable =  PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        Page<Product> productPage = productService.getPagingProducts(pageable);

        Map<String, Object> response = new HashMap<>();
        response.put("content", productPage.getContent());
        response.put("totalPages", productPage.getTotalPages());
        response.put("currentPage", productPage.getNumber());


        return ResponseEntity.ok(response);
    }
    @GetMapping("/admin")
    public ResponseEntity<List<Product>> getAllProduct() {
        return ResponseEntity.ok(productService.getAllProducts());
    }
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProduct(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    @PostMapping
    public ResponseEntity<Product> createProduct(
            @RequestPart Product product,
            @RequestPart MultipartFile file
           ) {
        try {
            Product createdProduct = productService.createProduct(product, file);
            return ResponseEntity.ok(createdProduct);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Update an existing product
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(
            @PathVariable Long id,
            @RequestPart Product product,
            @RequestPart(required = false) MultipartFile file) {
        try {
            Product updatedProduct = productService.updateProduct(id, product, file);
            return ResponseEntity.ok(updatedProduct);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    // New endpoints
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<Map<String, Object>> getProductsByCategoryId(@PathVariable Long categoryId,@RequestParam(defaultValue = "0") int page,
                                                 @RequestParam(defaultValue = "5") int size) {
        Pageable pageable =  PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        Page<Product> productPage = productService.getPagingProductsByCategoryId(pageable,categoryId);

        Map<String, Object> response = new HashMap<>();
        response.put("content", productPage.getContent());
        response.put("totalPages", productPage.getTotalPages());
        response.put("currentPage", productPage.getNumber());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/subcategory/{subcategoryId}")
    public ResponseEntity<Map<String, Object>> getProductsBySubcategoryId(@PathVariable Long subcategoryId,@RequestParam(defaultValue = "0") int page,
                                                    @RequestParam(defaultValue = "5") int size) {
        Pageable pageable =  PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        Page<Product> productPage = productService.getProductsBySubcategoryId(pageable,subcategoryId);

        Map<String, Object> response = new HashMap<>();
        response.put("content", productPage.getContent());
        response.put("totalPages", productPage.getTotalPages());
        response.put("currentPage", productPage.getNumber());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/brand/{brandId}") // New endpoint
    public ResponseEntity<Map<String, Object>> getProductsByBrandId(@PathVariable Long brandId,@RequestParam(defaultValue = "0") int page,
                                                                          @RequestParam(defaultValue = "5") int size) {
        Pageable pageable =  PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        Page<Product> productPage = productService.getPagingProductsByBrandId(pageable,brandId);

        Map<String, Object> response = new HashMap<>();
        response.put("content", productPage.getContent());
        response.put("totalPages", productPage.getTotalPages());
        response.put("currentPage", productPage.getNumber());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/search") // New endpoint
    public List<Product> getProductsByBrandId(@RequestParam String key) {
        return productService.searchProduct(key);
    }


    @GetMapping("/{id}/stock")
    public ResponseEntity<Integer> getTotalStockForProduct(@PathVariable Long id) {
        Integer totalStock = productService.getTotalStockForProduct(id);
        return ResponseEntity.ok(totalStock != null ? totalStock : 0);
    }

//    @GetMapping("/{id}/stock-by-color")
//    public ResponseEntity<Map<String, Integer>> getStockByColor(@PathVariable Long id) {
//        return ResponseEntity.ok(productService.getStockByColor(id));
//    }
}