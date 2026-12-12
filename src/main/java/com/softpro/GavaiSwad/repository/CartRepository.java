
package com.softpro.GavaiSwad.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.softpro.GavaiSwad.model.entity.Cart;

public interface CartRepository extends JpaRepository<Cart, Integer> {

    List<Cart> findByCustomer_CustomerId(Integer customerId);

    Optional<Cart> findByCustomer_CustomerIdAndProduct_ProductId(
            Integer customerId, Integer productId);

    Optional<Cart> findByCartIdAndCustomer_CustomerId(
            Integer cartId, Integer customerId);
}
