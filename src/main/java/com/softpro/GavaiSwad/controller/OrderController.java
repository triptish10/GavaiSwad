package com.softpro.GavaiSwad.controller;

import com.softpro.GavaiSwad.model.entity.Order;
import com.softpro.GavaiSwad.service.CartService;
import com.softpro.GavaiSwad.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class OrderController {
    private final OrderService orderService;
    private final CartService cartService;
    public OrderController(OrderService orderService, CartService cartService) {
        this.orderService = orderService;
        this.cartService = cartService;
    }

    @GetMapping("/checkout")
    public String checkout(HttpSession session, Model model) {
        Integer customerId = (Integer) session.getAttribute("customerId");
        if (customerId == null) return "redirect:/login";
        var items = cartService.getAllCartItems(customerId);
        if (items.isEmpty()) return "redirect:/cart";
        model.addAttribute("cartItems", items);
        return "customer/checkout";
    }

    @PostMapping("/checkout/place-order")
    public String placeOrder(@RequestParam("deliveryAddress") String deliveryAddress,
                             HttpSession session, Model model,
                             RedirectAttributes redirectAttributes) {
        Integer customerId = (Integer) session.getAttribute("customerId");
        if (customerId == null) return "redirect:/login";
        String address = deliveryAddress == null ? "" : deliveryAddress.trim();
        if (address.length() < 10 || address.length() > 500) {
            model.addAttribute("error", "Please enter a valid delivery address (10–500 characters).");
            model.addAttribute("deliveryAddress", address);
            model.addAttribute("cartItems", cartService.getAllCartItems(customerId));
            return "customer/checkout";
        }
        try {
            Order order = orderService.placeOrder(customerId, address);
            redirectAttributes.addFlashAttribute("orderId", order.getOrderId());
            redirectAttributes.addFlashAttribute("totalAmount", order.getTotalAmount());
            return "redirect:/order-confirmation";
        } catch (IllegalStateException | IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("deliveryAddress", address);
            model.addAttribute("cartItems", cartService.getAllCartItems(customerId));
            return "customer/checkout";
        }
    }

    @GetMapping("/order-confirmation")
    public String orderConfirmation(@RequestParam(required = false) Integer orderId,
                                    HttpSession session, Model model) {
        if (orderId != null) {
            Integer customerId = (Integer) session.getAttribute("customerId");
            if (customerId == null) return "redirect:/login";
            try {
                Order order = orderService.getCustomerOrderById(customerId, orderId);
                model.addAttribute("orderId", order.getOrderId());
                model.addAttribute("totalAmount", order.getTotalAmount());
            } catch (IllegalArgumentException ex) {
                return "redirect:/my-orders";
            }
        }
        return "customer/order-confirmation";
    }

    @GetMapping("/my-orders")
    public String myOrders(HttpSession session, Model model) {
        Integer customerId = (Integer) session.getAttribute("customerId");
        if (customerId == null) return "redirect:/login";
        model.addAttribute("orders", orderService.getCustomerOrders(customerId));
        return "customer/my-orders";
    }
}
