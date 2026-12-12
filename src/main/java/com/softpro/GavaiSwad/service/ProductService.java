package com.softpro.GavaiSwad.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.softpro.GavaiSwad.model.entity.Product;
import com.softpro.GavaiSwad.repository.ProductRepository;

@Service
public class ProductService {

    @Autowired
    private ProductRepository repository;

    public Product save(Product product) {
        return repository.save(product);
    }

    public List<Product> getAll() {
        return repository.findAll();
    }

    public Product getById(Integer id) {
        return repository.findById(id).orElse(null);
    }

    public void delete(Integer id) {
        repository.deleteById(id);
    }

    public List<Product> searchProducts(String keyword) {
        if (keyword == null || keyword.isBlank()) return getAll();
        return repository.findByProductStatusIgnoreCaseAndProductNameContainingIgnoreCase("Active", keyword.trim());
    }

    public long count() {
        return repository.count();
    }
}