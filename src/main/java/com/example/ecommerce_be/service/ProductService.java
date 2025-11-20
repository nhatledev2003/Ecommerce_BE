package com.example.ecommerce_be.service;

import com.example.ecommerce_be.model.Product;
import com.example.ecommerce_be.model.Stock;
import com.example.ecommerce_be.repository.ProductRepository;
import com.example.ecommerce_be.repository.StockRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ProductService {
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private CloudinaryService cloudinaryService;
    @Autowired
    private StockRepository stockRepository;
    @Autowired
    private StockService stockService;
    public Page<Product> getPagingProducts(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    public List<Product> getAllProducts() {
       return productRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));

    }
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }


    public Product createProduct(Product product, MultipartFile file) {

        if (file != null) {
            product.setImage(cloudinaryService.uploadFile(file, "products"));
        }
        Map<String, Integer> sizeOrder = new HashMap<>();
        sizeOrder.put("S", 1);
        sizeOrder.put("M", 2);
        sizeOrder.put("L", 3);
        sizeOrder.put("XL", 4);
        sizeOrder.put("XXL", 5);

        // Sort sizes according to custom order
        product.setSizes(product.getSizes().stream()
                .sorted(Comparator.comparing(size -> sizeOrder.getOrDefault(size, Integer.MAX_VALUE)))
                .collect(Collectors.toList()));
        product.setColors(product.getColors().stream()
                .sorted()
                .collect(Collectors.toList()));
        Product p = productRepository.save(product);
        System.out.println(p.getId());
        for(String color : p.getColors()) {
            for(String size : p.getSizes()) {
                Stock stock = new Stock();
                stock.setProduct(p);
                stock.setColor(color);
                stock.setSize(size);
                stock.setQuantity(0);
                stockService.saveStock(stock);
            }
        }


        return p;
    }


    public Product updateProduct(Long id, Product product, MultipartFile file) {
        Product existingProduct = getProductById(id);


        existingProduct.setName(product.getName());
        existingProduct.setBrandId(product.getBrandId());
        existingProduct.setSubcategoryId(product.getSubcategoryId());
        existingProduct.setCategoryId(product.getCategoryId());
        existingProduct.setPrice(product.getPrice());
        existingProduct.setSale(product.getSale());
        existingProduct.setRating(product.getRating());
        Map<String, Integer> sizeOrder = new HashMap<>();
        sizeOrder.put("S", 1);
        sizeOrder.put("M", 2);
        sizeOrder.put("L", 3);
        sizeOrder.put("XL", 4);
        sizeOrder.put("XXL", 5);


        existingProduct.setSizes(product.getSizes().stream()
                .sorted(Comparator.comparing(size -> sizeOrder.getOrDefault(size, Integer.MAX_VALUE)))
                .collect(Collectors.toList()));
        existingProduct.setColors(product.getColors().stream()
                .sorted()
                .collect(Collectors.toList()));
        productRepository.save(existingProduct);
        if (file != null) {
            existingProduct.setImage(cloudinaryService.uploadFile(file, "products"));
        }

        return productRepository.save(existingProduct);
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }


    public Page<Product> getPagingProductsByCategoryId(Pageable pageable,Long categoryId) {
        return productRepository.findByCategoryId(pageable,categoryId);
    }
    public Page<Product> getPagingProductsByBrandId(Pageable pageable,Long brandId) {
        return productRepository.findByBrandId(pageable,brandId);
    }

    public Page<Product> getProductsBySubcategoryId(Pageable pageable,Long subcategoryId) {
        return productRepository.findBySubcategoryId(pageable,subcategoryId);
    }

    public List<Product> getProductsByBrandId(Long brandId) {
        return productRepository.findByBrandId(brandId); // New method
    }


    public List<Product> searchProduct(String key) {
        return productRepository.searchByKey(key);
    }
    public Integer getTotalStockForProduct(Long productId) {
        return stockRepository.getTotalQuantityByProduct(productId);
    }

    public Map<String, Integer> getStockByColor(Long productId) {
        Optional<Product> productOpt = productRepository.findById(productId);

        if (productOpt.isPresent()) {
            Product product = productOpt.get();
            Map<String, Integer> colorStock = new HashMap<>();

            for (String color : product.getColors()) {
                Integer quantity = stockRepository.getTotalQuantityByProductAndColor(productId, color);
                colorStock.put(color, quantity != null ? quantity : 0);
            }

            return colorStock;
        }

        return new HashMap<>();
    }
}