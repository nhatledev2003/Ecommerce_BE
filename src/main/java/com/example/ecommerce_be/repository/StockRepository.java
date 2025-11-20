package com.example.ecommerce_be.repository;

import com.example.ecommerce_be.model.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StockRepository extends JpaRepository<Stock, Long> {

    List<Stock> findByProductId(Long productId);

    List<Stock> findByProductIdAndColor(Long productId, String color);

    List<Stock> findByProductIdAndSize(Long productId, String size);

    Stock findByProductIdAndColorAndSize(Long productId, String color, String size);

    @Query("SELECT SUM(s.quantity) FROM Stock s WHERE s.productId = :productId")
    Integer getTotalQuantityByProduct(@Param("productId") Long productId);

    @Query("SELECT SUM(s.quantity) FROM Stock s WHERE s.productId = :productId AND s.color = :color")
    Integer getTotalQuantityByProductAndColor(@Param("productId") Long productId, @Param("color") String color);
}