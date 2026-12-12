
package com.softpro.GavaiSwad.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.softpro.GavaiSwad.model.entity.Customer;
import com.softpro.GavaiSwad.repository.CustomerRepository;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository repository;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    // Register customer with password hashing
    public Customer save(Customer customer) {

        if (customer == null || customer.getCustomerName() == null || customer.getCustomerName().isBlank()) {
            throw new IllegalArgumentException("Name is required.");
        }
        if (customer.getCustomerEmail() == null || customer.getCustomerEmail().isBlank()) {
            throw new IllegalArgumentException("Email is required.");
        }
        if (customer.getCustomerPassword() == null || customer.getCustomerPassword().length() < 8) {
            throw new IllegalArgumentException("Password must contain at least 8 characters.");
        }
        String email = customer.getCustomerEmail().trim().toLowerCase(java.util.Locale.ROOT);

        // Prevent duplicate email registration
        if (repository.findByCustomerEmail(email).isPresent()) {
            throw new IllegalArgumentException(
                    "An account with this email already exists.");
        }

        customer.setCustomerEmail(email);

        // Never store the original password
        customer.setCustomerPassword(
                passwordEncoder.encode(customer.getCustomerPassword()));

        return repository.save(customer);
    }

    // Find customer by email
    public Optional<Customer> findByEmail(String email) {
        if (email == null || email.isBlank()) return Optional.empty();
        return repository.findByCustomerEmail(email.trim().toLowerCase(java.util.Locale.ROOT));
    }

    // Verify password against its BCrypt hash
    public boolean login(String email, String password) {

        if (email == null || email.isBlank() || password == null) return false;
        Optional<Customer> customer =
                repository.findByCustomerEmail(email.trim().toLowerCase(java.util.Locale.ROOT));

        if (customer.isPresent()) {
            String hashedPassword =
                    customer.get().getCustomerPassword();

            return hashedPassword != null
                    && passwordEncoder.matches(password, hashedPassword);
        }

        return false;
    }
}