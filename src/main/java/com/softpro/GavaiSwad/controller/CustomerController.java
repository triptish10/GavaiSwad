
package com.softpro.GavaiSwad.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.softpro.GavaiSwad.model.entity.Customer;
import com.softpro.GavaiSwad.service.CustomerService;

@Controller
public class CustomerController {

    @Autowired
    private CustomerService service;

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("customer", new Customer());
        return "customer/register";
    }

    @PostMapping("/register")
    public String registerCustomer(
            @ModelAttribute Customer customer,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            service.save(customer);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Registration successful! Please log in.");

            return "redirect:/login";

        } catch (IllegalArgumentException e) {
            model.addAttribute("customer", customer);
            model.addAttribute("error", e.getMessage());
            return "customer/register";
        }
    }

    @GetMapping("/login")
    public String loginPage() {
        return "customer/login";
    }

    @PostMapping("/login")
    public String loginCustomer(
            @RequestParam String email,
            @RequestParam String password,
            Model model,
            HttpSession session,
            HttpServletRequest request) {

        boolean success = service.login(email, password);

        if (success) {
            request.changeSessionId();
            Customer customer = service.findByEmail(email).orElseThrow();

            session.setAttribute("customerId", customer.getCustomerId());
            session.setAttribute("customerName", customer.getCustomerName());
            session.setAttribute("customerEmail", customer.getCustomerEmail());

            return "redirect:/";
        }

        model.addAttribute("error", "Invalid email or password.");
        return "customer/login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session,
                         RedirectAttributes redirectAttributes) {

        session.invalidate();

        redirectAttributes.addFlashAttribute(
                "success", "You have been logged out successfully.");

        return "redirect:/login";
    }
}
