
package com.softpro.GavaiSwad.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.softpro.GavaiSwad.model.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Integer> {

    List<Order> findByCustomer_CustomerIdOrderByOrderDateDesc(
            Integer customerId);

    Optional<Order> findByRazorpayOrderIdAndCustomer_CustomerId(
            String razorpayOrderId, Integer customerId);
}
