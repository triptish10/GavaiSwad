package com.softpro.GavaiSwad.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.softpro.GavaiSwad.model.entity.Brand;
import com.softpro.GavaiSwad.repository.BrandRepository;

@Service
public class BrandService {

    @Autowired
    private BrandRepository repository;

    public Brand save(Brand brand) {
        return repository.save(brand);
    }

    public List<Brand> getAll() {
        return repository.findAll();
    }

    public Brand getById(Integer id) {
        return repository.findById(id).orElse(null);
    }

    public void delete(Integer id) {
        repository.deleteById(id);
    }

    public long count() {
        return repository.count();
    }
}