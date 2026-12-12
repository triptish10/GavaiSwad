package com.softpro.GavaiSwad.service;

import com.softpro.GavaiSwad.model.entity.Cart;
import com.softpro.GavaiSwad.model.entity.Customer;
import com.softpro.GavaiSwad.model.entity.Product;
import com.softpro.GavaiSwad.repository.CartRepository;
import com.softpro.GavaiSwad.repository.CustomerRepository;
import com.softpro.GavaiSwad.repository.ProductRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartService {
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;

    public CartService(CartRepository cartRepository,
                       ProductRepository productRepository,
                       CustomerRepository customerRepository) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional
    public void addToCart(Integer customerId, Integer productId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer account not found."));
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found."));
        if (product.getProductStatus() != null && !"active".equalsIgnoreCase(product.getProductStatus())) {
            throw new IllegalStateException("This product is currently unavailable.");
        }
        int stock = product.getProductQty() == null ? 0 : product.getProductQty();
        if (stock <= 0) throw new IllegalStateException("This product is out of stock.");

        Optional<Cart> existing = cartRepository.findByCustomer_CustomerIdAndProduct_ProductId(customerId, productId);
        if (existing.isPresent()) {
            Cart cart = existing.get();
            int current = cart.getQuantity() == null ? 0 : cart.getQuantity();
            if (current >= stock) throw new IllegalStateException("Only " + stock + " item(s) are available.");
            cart.setQuantity(current + 1);
            cartRepository.save(cart);
        } else {
            Cart cart = new Cart();
            cart.setCustomer(customer);
            cart.setProduct(product);
            cart.setQuantity(1);
            cartRepository.save(cart);
        }
    }

    @Transactional(readOnly = true)
    public List<Cart> getAllCartItems(Integer customerId) {
        return cartRepository.findByCustomer_CustomerId(customerId);
    }

    @Transactional
    public void increaseQuantity(Integer customerId, Integer cartId) {
        Cart cart = ownedCart(customerId, cartId);
        int stock = cart.getProduct().getProductQty() == null ? 0 : cart.getProduct().getProductQty();
        int current = cart.getQuantity() == null ? 0 : cart.getQuantity();
        if (current >= stock) throw new IllegalStateException("Stock limit reached.");
        cart.setQuantity(current + 1);
        cartRepository.save(cart);
    }

    @Transactional
    public void decreaseQuantity(Integer customerId, Integer cartId) {
        Cart cart = ownedCart(customerId, cartId);
        int current = cart.getQuantity() == null ? 0 : cart.getQuantity();
        if (current <= 1) cartRepository.delete(cart);
        else { cart.setQuantity(current - 1); cartRepository.save(cart); }
    }

    @Transactional
    public void removeItem(Integer customerId, Integer cartId) {
        cartRepository.findByCartIdAndCustomer_CustomerId(cartId, customerId)
                .ifPresent(cartRepository::delete);
    }

    private Cart ownedCart(Integer customerId, Integer cartId) {
        return cartRepository.findByCartIdAndCustomer_CustomerId(cartId, customerId)
                .orElseThrow(() -> new IllegalArgumentException("Cart item not found."));
    }
}
