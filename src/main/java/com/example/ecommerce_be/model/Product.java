package com.example.ecommerce_be.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Data
@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "brand_id", nullable = false)
    private Long brandId;

    @Column(name = "subcategory_id", nullable = false)
    private Long subcategoryId;

    @Column(nullable = false)
    private Double price;



    @Column(nullable = true)
    private String image;


    @Column(nullable = true)
    private Boolean sale ;

    @Column(nullable = true)
    private Double rating;

    @Column(name = "category_id", nullable = false)
    private Long categoryId;
    @Column(name = "cluster_group")
    private Integer clusterGroup;
    @ElementCollection
    @CollectionTable(name = "products_sizes", joinColumns = @JoinColumn(name = "product_id"))
    @Column(name = "size")
    private List<String> sizes;

    @ElementCollection
    @CollectionTable(name = "products_colors", joinColumns = @JoinColumn(name = "product_id"))
    @Column(name = "color")
    private List<String> colors;



    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<Stock> stocks;
    @JsonIgnore
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderDetail> orderDetails;

    @JsonIgnore
    @Column(name = "have_sold")
    private Integer haveSold = 0;
}