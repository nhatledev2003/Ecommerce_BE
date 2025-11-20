package com.example.ecommerce_be.service;

import com.example.ecommerce_be.model.ProductStocksDTO;
import com.example.ecommerce_be.model.Stock;
import com.example.ecommerce_be.repository.ProductRepository;
import com.example.ecommerce_be.repository.StockRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class StockService {

    @Autowired
    private StockRepository stockRepository;
    @Autowired
    private ProductRepository productRepository;
    public List<Stock> getAllStocks() {
        return stockRepository.findAll(Sort.by(Sort.Direction.ASC, "product_id"));
    }
    public List<ProductStocksDTO> transformStocks() {

        List<Stock> stocks = stockRepository.findAll(Sort.by(Sort.Direction.ASC, "product_id"));
        Map<Long, List<Stock>> groupedStocks = stocks.stream()
                .collect(Collectors.groupingBy(
                        stock -> stock.getProductId() != null ? stock.getProductId() : 0L
                ));

        // Convert the map to a list of ProductStocksDTO
        List<ProductStocksDTO> result = new ArrayList<>();
        for (Map.Entry<Long, List<Stock>> entry : groupedStocks.entrySet()) {
            String productId = entry.getKey() != 0L ? entry.getKey().toString() : "null";
            result.add(new ProductStocksDTO(Long.parseLong(productId), entry.getKey() == 0L ? entry.getValue() : entry.getValue(),stockRepository.getTotalQuantityByProduct(Long.parseLong(productId))));
        }

        return result;
    }
    public List<Stock> getStocksByProductId(Long productId) {
        return stockRepository.findByProductId(productId);
    }

    public List<Stock> getStocksByProductAndColor(Long productId, String color) {
        return stockRepository.findByProductIdAndColor(productId, color);
    }

    public Optional<Stock> getStockById(Long id) {
        return stockRepository.findById(id);
    }

    public Stock saveStock(Stock stock) {

        Stock create = new Stock();
        create.setSize(stock.getSize());
        create.setProduct(stock.getProduct());
        create.setColor(stock.getColor());
        create.setQuantity(stock.getQuantity());
        return stockRepository.save(stock);
    }

    public void updateStock(Long id, Integer newQuantity) {
        Optional<Stock> stockOpt = stockRepository.findById(id);
        if (stockOpt.isPresent()) {
            Stock stock = stockOpt.get();
            stock.setQuantity(newQuantity);
            stockRepository.save(stock);
        }
    }

    public void deleteStock(Long id) {
        stockRepository.deleteById(id);
    }

    public Integer getTotalQuantityByProduct(Long productId) {
        return stockRepository.getTotalQuantityByProduct(productId);
    }

    public Integer getTotalQuantityByProductAndColor(Long productId, String color) {
        return stockRepository.getTotalQuantityByProductAndColor(productId, color);
    }
}