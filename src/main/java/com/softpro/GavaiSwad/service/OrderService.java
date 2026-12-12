package com.softpro.GavaiSwad.service;

import com.softpro.GavaiSwad.model.entity.Cart;
import com.softpro.GavaiSwad.model.entity.Customer;
import com.softpro.GavaiSwad.model.entity.Order;
import com.softpro.GavaiSwad.model.entity.OrderItem;
import com.softpro.GavaiSwad.model.entity.Product;
import com.softpro.GavaiSwad.repository.CartRepository;
import com.softpro.GavaiSwad.repository.CustomerRepository;
import com.softpro.GavaiSwad.repository.OrderRepository;
import com.softpro.GavaiSwad.repository.ProductRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository, CartRepository cartRepository,
                        CustomerRepository customerRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public Order placeOrder(Integer customerId, String deliveryAddress) {
        if (deliveryAddress == null || deliveryAddress.trim().length() < 10 || deliveryAddress.trim().length() > 500) {
            throw new IllegalArgumentException("Please enter a valid delivery address.");
        }
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found."));
        List<Cart> cartItems = cartRepository.findByCustomer_CustomerId(customerId);
        if (cartItems.isEmpty()) throw new IllegalStateException("Your cart is empty.");

        Order order = new Order();
        order.setCustomer(customer);
        order.setOrderStatus("PLACED");
        order.setPaymentMethod("COD");
        order.setPaymentStatus("PENDING");
        order.setOrderDate(LocalDateTime.now());
        order.setDeliveryAddress(deliveryAddress.trim());

        double totalAmount = 0.0;
        for (Cart cartItem : cartItems) {
            Product product = productRepository.findById(cartItem.getProduct().getProductId())
                    .orElseThrow(() -> new IllegalStateException("A product in your cart no longer exists."));
            int quantity = cartItem.getQuantity() == null ? 0 : cartItem.getQuantity();
            int stock = product.getProductQty() == null ? 0 : product.getProductQty();
            if (quantity <= 0) throw new IllegalStateException("Cart contains an invalid quantity.");
            if (product.getProductStatus() != null && !"active".equalsIgnoreCase(product.getProductStatus()))
                throw new IllegalStateException(product.getProductName() + " is currently unavailable.");
            if (stock < quantity) throw new IllegalStateException("Insufficient stock for " + product.getProductName() + ". Available: " + stock);
            if (product.getProductSellingPrice() == null || product.getProductSellingPrice() < 0)
                throw new IllegalStateException("Invalid price for " + product.getProductName() + ".");

            double unitPrice = product.getProductSellingPrice();
            double subtotal = unitPrice * quantity;
            totalAmount += subtotal;

            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setQuantity(quantity);
            orderItem.setUnitPrice(unitPrice); // snapshot price at time of purchase
            orderItem.setSubtotal(subtotal);
            order.addOrderItem(orderItem);

            product.setProductQty(stock - quantity);
            productRepository.save(product);
        }

        order.setTotalAmount(totalAmount);
        Order savedOrder = orderRepository.save(order);
        cartRepository.deleteAll(cartItems);
        return savedOrder;
    }

    /** Creates a local pending order for Razorpay without reducing stock or clearing the cart. */
    @Transactional
    public Order createPendingOnlineOrder(Integer customerId, String deliveryAddress) {
        if (deliveryAddress == null || deliveryAddress.trim().length() < 10 || deliveryAddress.trim().length() > 500) {
            throw new IllegalArgumentException("Please enter a valid delivery address.");
        }
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found."));
        List<Cart> cartItems = cartRepository.findByCustomer_CustomerId(customerId);
        if (cartItems.isEmpty()) throw new IllegalStateException("Your cart is empty.");

        Order order = new Order();
        order.setCustomer(customer);
        order.setOrderStatus("PENDING_PAYMENT");
        order.setPaymentMethod("RAZORPAY");
        order.setPaymentStatus("CREATED");
        order.setOrderDate(LocalDateTime.now());
        order.setDeliveryAddress(deliveryAddress.trim());

        double totalAmount = 0.0;
        for (Cart cartItem : cartItems) {
            Product product = productRepository.findById(cartItem.getProduct().getProductId())
                    .orElseThrow(() -> new IllegalStateException("A product in your cart no longer exists."));
            int quantity = cartItem.getQuantity() == null ? 0 : cartItem.getQuantity();
            int stock = product.getProductQty() == null ? 0 : product.getProductQty();
            if (quantity <= 0) throw new IllegalStateException("Cart contains an invalid quantity.");
            if (product.getProductStatus() != null && !"active".equalsIgnoreCase(product.getProductStatus()))
                throw new IllegalStateException(product.getProductName() + " is currently unavailable.");
            if (stock < quantity) throw new IllegalStateException("Insufficient stock for " + product.getProductName() + ". Available: " + stock);
            if (product.getProductSellingPrice() == null || product.getProductSellingPrice() < 0)
                throw new IllegalStateException("Invalid price for " + product.getProductName() + ".");

            double unitPrice = product.getProductSellingPrice();
            double subtotal = unitPrice * quantity;
            totalAmount += subtotal;
            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setQuantity(quantity);
            orderItem.setUnitPrice(unitPrice);
            orderItem.setSubtotal(subtotal);
            order.addOrderItem(orderItem);
        }
        order.setTotalAmount(totalAmount);
        return orderRepository.save(order);
    }

    @Transactional
    public void attachRazorpayOrderId(Integer localOrderId, String razorpayOrderId) {
        Order order = orderRepository.findById(localOrderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found."));
        if (!"PENDING_PAYMENT".equals(order.getOrderStatus()))
            throw new IllegalStateException("This order is not awaiting payment.");
        order.setRazorpayOrderId(razorpayOrderId);
        orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public Order getOnlineOrder(Integer customerId, String razorpayOrderId) {
        return orderRepository.findByRazorpayOrderIdAndCustomer_CustomerId(razorpayOrderId, customerId)
                .orElseThrow(() -> new IllegalArgumentException("Payment order not found."));
    }

    /** Mark an online order placed only after the gateway signature and captured status are verified. */
    @Transactional
    public Order completeOnlinePayment(Integer customerId, String razorpayOrderId, String paymentId) {
        Order order = orderRepository.findByRazorpayOrderIdAndCustomer_CustomerId(razorpayOrderId, customerId)
                .orElseThrow(() -> new IllegalArgumentException("Payment order not found."));
        if ("PAID".equalsIgnoreCase(order.getPaymentStatus())) return order; // idempotent callback
        if (!"PENDING_PAYMENT".equals(order.getOrderStatus()))
            throw new IllegalStateException("This order is no longer awaiting payment.");

        for (OrderItem item : order.getOrderItems()) {
            Product product = productRepository.findById(item.getProduct().getProductId())
                    .orElseThrow(() -> new IllegalStateException("A product in this order no longer exists."));
            int quantity = item.getQuantity() == null ? 0 : item.getQuantity();
            int stock = product.getProductQty() == null ? 0 : product.getProductQty();
            if (quantity <= 0 || stock < quantity)
                throw new IllegalStateException("Payment was received but stock is no longer available for " + product.getProductName() + ". Contact support for a refund.");
            product.setProductQty(stock - quantity);
            productRepository.save(product);
        }

        order.setRazorpayPaymentId(paymentId);
        order.setPaymentStatus("PAID");
        order.setOrderStatus("PLACED");
        orderRepository.save(order);
        List<Cart> cartItems = cartRepository.findByCustomer_CustomerId(customerId);
        cartRepository.deleteAll(cartItems);
        return order;
    }

    @Transactional(readOnly = true)
    public Order getCustomerOrderById(Integer customerId, Integer orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found."));
        if (order.getCustomer() == null || !customerId.equals(order.getCustomer().getCustomerId()))
            throw new IllegalArgumentException("Order not found.");
        return order;
    }

    @Transactional(readOnly = true)
    public List<Order> getCustomerOrders(Integer customerId) {
        return orderRepository.findByCustomer_CustomerIdOrderByOrderDateDesc(customerId);
    }

    @Transactional(readOnly = true)
    public List<Order> getAllOrders() {
        return orderRepository.findAll(Sort.by(Sort.Direction.DESC, "orderDate"));
    }

    @Transactional
    public void updateOrderStatus(Integer orderId, String status) {
        if (status == null) throw new IllegalArgumentException("Invalid order status.");
        String normalized = status.trim().toUpperCase();
        if (!Set.of("PLACED", "CONFIRMED", "SHIPPED", "DELIVERED", "CANCELLED").contains(normalized))
            throw new IllegalArgumentException("Invalid order status.");

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found."));
        String previous = order.getOrderStatus();
        Set<String> allowedNext = switch (previous == null ? "" : previous) {
            case "PLACED" -> Set.of("PLACED", "CONFIRMED", "CANCELLED");
            case "CONFIRMED" -> Set.of("CONFIRMED", "SHIPPED", "CANCELLED");
            case "SHIPPED" -> Set.of("SHIPPED", "DELIVERED");
            case "DELIVERED" -> Set.of("DELIVERED");
            case "CANCELLED" -> Set.of("CANCELLED");
            default -> Set.of(normalized);
        };
        if (!allowedNext.contains(normalized)) {
            throw new IllegalArgumentException("Invalid status transition from " + previous + " to " + normalized + ".");
        }
        if (!"CANCELLED".equals(previous) && "CANCELLED".equals(normalized)) {
            for (OrderItem item : order.getOrderItems()) {
                Product product = item.getProduct();
                int currentStock = product.getProductQty() == null ? 0 : product.getProductQty();
                product.setProductQty(currentStock + item.getQuantity());
                productRepository.save(product);
            }
        }
        order.setOrderStatus(normalized);
        orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public long count() {
        return orderRepository.count();
    }
}
