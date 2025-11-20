package com.example.ecommerce_be.repository;

import com.example.ecommerce_be.model.Product;
import com.example.ecommerce_be.model.ProductReportDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Pageable;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    Page<Product> findByCategoryId(Pageable pageable,Long categoryId);

    Page<Product> findBySubcategoryId(Pageable pageable,Long subcategoryId);
    Page<Product> findByBrandId(Pageable pageable,Long brandId);
    List<Product> findByBrandId(Long brandId); // New method
    Page<Product> findAll(Pageable pageable);
    List<Product> findAll();

    @Query("SELECT p FROM Product p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :key, '%'))")
    List<Product> searchByKey(String key);


}