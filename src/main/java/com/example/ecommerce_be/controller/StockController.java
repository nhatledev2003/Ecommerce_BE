package com.example.ecommerce_be.controller;

import com.example.ecommerce_be.model.ProductStocksDTO;
import com.example.ecommerce_be.model.Stock;
import com.example.ecommerce_be.service.StockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/stocks")
public class StockController {

    @Autowired
    private StockService stockService;

    @GetMapping
    public ResponseEntity<List<ProductStocksDTO>> getAllStocks() {
        return ResponseEntity.ok(stockService.transformStocks());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Stock> getStockById(@PathVariable Long id) {
        Optional<Stock> stock = stockService.getStockById(id);
        return stock.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<Stock>> getStocksByProductId(@PathVariable Long productId) {
        return ResponseEntity.ok(stockService.getStocksByProductId(productId));
    }

    @GetMapping("/product/{productId}/color/{color}")
    public ResponseEntity<List<Stock>> getStocksByProductAndColor(
            @PathVariable Long productId,
            @PathVariable String color) {
        return ResponseEntity.ok(stockService.getStocksByProductAndColor(productId, color));
    }

    @PostMapping
    public ResponseEntity<Stock> createStock(@RequestBody Stock stock) {
        return new ResponseEntity<>(stockService.saveStock(stock), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Stock> updateStock(@PathVariable Long id, @RequestBody Stock stock) {
        Optional<Stock> existingStock = stockService.getStockById(id);

        if (existingStock.isPresent()) {
            stock.setId(id);
            return ResponseEntity.ok(stockService.saveStock(stock));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/{id}/quantity/{quantity}")
    public ResponseEntity<Void> updateStockQuantity(
            @PathVariable Long id,
            @PathVariable Integer quantity) {
        Optional<Stock> existingStock = stockService.getStockById(id);

        if (existingStock.isPresent()) {
            stockService.updateStock(id, quantity);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStock(@PathVariable Long id) {
        Optional<Stock> existingStock = stockService.getStockById(id);

        if (existingStock.isPresent()) {
            stockService.deleteStock(id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/product/{productId}/total")
    public ResponseEntity<Integer> getTotalQuantityByProduct(@PathVariable Long productId) {
        Integer total = stockService.getTotalQuantityByProduct(productId);
        return ResponseEntity.ok(total != null ? total : 0);
    }

    @GetMapping("/product/{productId}/color/{color}/total")
    public ResponseEntity<Integer> getTotalQuantityByProductAndColor(
            @PathVariable Long productId,
            @PathVariable String color) {
        Integer total = stockService.getTotalQuantityByProductAndColor(productId, color);
        return ResponseEntity.ok(total != null ? total : 0);
    }
}