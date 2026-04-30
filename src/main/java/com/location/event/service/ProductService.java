package com.location.event.service;

import com.location.event.entity.Product;

import java.util.List;

public interface ProductService {
    List<Product> getAllProducts();
    List<Product> getFeaturedProducts(int limit);
    List<Product> getProductsOnSale();
    Product save(Product product);
    void delete(Long id);
    Product getById(Long id);
    List<Product> getByCategory(Long categoryId);
    List<Product> searchProducts(String query);
}