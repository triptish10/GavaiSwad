package com.softpro.GavaiSwad.controller;

import com.softpro.GavaiSwad.service.CartService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CartController {
    private final CartService cartService;
    public CartController(CartService cartService) { this.cartService = cartService; }

    @PostMapping("/cart/add/{id}")
    public String addToCart(@PathVariable Integer id, HttpSession session,
                            RedirectAttributes flash) {
        Integer customerId = (Integer) session.getAttribute("customerId");
        if (customerId == null) return "redirect:/login";
        try {
            cartService.addToCart(customerId, id);
            flash.addFlashAttribute("success", "Product added to your cart.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/cart";
    }

    @GetMapping("/cart")
    public String cart(Model model, HttpSession session) {
        Integer customerId = (Integer) session.getAttribute("customerId");
        if (customerId == null) return "redirect:/login";
        model.addAttribute("cartItems", cartService.getAllCartItems(customerId));
        return "customer/cart";
    }

    @PostMapping("/cart/increase/{id}")
    public String increase(@PathVariable Integer id, HttpSession session, RedirectAttributes flash) {
        Integer customerId = (Integer) session.getAttribute("customerId");
        if (customerId == null) return "redirect:/login";
        try { cartService.increaseQuantity(customerId, id); }
        catch (IllegalArgumentException | IllegalStateException ex) { flash.addFlashAttribute("error", ex.getMessage()); }
        return "redirect:/cart";
    }

    @PostMapping("/cart/decrease/{id}")
    public String decrease(@PathVariable Integer id, HttpSession session, RedirectAttributes flash) {
        Integer customerId = (Integer) session.getAttribute("customerId");
        if (customerId == null) return "redirect:/login";
        try { cartService.decreaseQuantity(customerId, id); }
        catch (IllegalArgumentException ex) { flash.addFlashAttribute("error", ex.getMessage()); }
        return "redirect:/cart";
    }

    @PostMapping("/cart/remove/{id}")
    public String remove(@PathVariable Integer id, HttpSession session) {
        Integer customerId = (Integer) session.getAttribute("customerId");
        if (customerId == null) return "redirect:/login";
        cartService.removeItem(customerId, id);
        return "redirect:/cart";
    }
}
