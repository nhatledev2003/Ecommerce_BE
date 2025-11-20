package com.example.ecommerce_be.model;

import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.stream.Collectors;

import com.example.Ecommerce_Be.model.Stock;

// This represents a single group of stocks by product
public class ProductStocksDTO {
    private long product;

    private List<Stock> data;
    private long total;
    public ProductStocksDTO(long product, List<Stock> data, long total ) {
        this.product = product;
        this.data = data;
        this.total = total;
    }
    public long getTotal() {return total;};

    public void setTotal(long total) {this.total=total;};

    public long getProduct() {
        return product;
    }

    public void setProduct(long product) {
        this.product = product;
    }

    public List<Stock> getData() {
        return data;
    }

    public void setData(List<Stock> data) {
        this.data = data;
    }
}
