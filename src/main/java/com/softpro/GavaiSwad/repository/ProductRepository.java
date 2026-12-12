package com.softpro.GavaiSwad.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.softpro.GavaiSwad.model.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Integer> {
    List<Product> findByProductNameContainingIgnoreCase(String keyword);
    List<Product> findByProductStatusIgnoreCaseAndProductNameContainingIgnoreCase(String status, String keyword);
}
