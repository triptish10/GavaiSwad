package com.softpro.GavaiSwad.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminAuthController {
    @Value("${app.admin.email:}")
    private String adminEmail;

    @Value("${app.admin.password:}")
    private String adminPassword;

    @GetMapping("/admin/login")
    public String loginPage() {
        return "admin/login";
    }

    @PostMapping("/admin/login")
    public String login(@RequestParam String email,
                        @RequestParam String password,
                        HttpServletRequest request,
                        Model model) {
        if (adminEmail == null || adminPassword == null
                || adminEmail.isBlank() || adminPassword.isBlank()) {
            model.addAttribute("error", "Admin credentials are not configured. Set ADMIN_EMAIL and ADMIN_PASSWORD.");
            return "admin/login";
        }

        if (adminEmail.equalsIgnoreCase(email.trim()) && adminPassword.equals(password)) {
            // Rotate the session identifier after authentication to reduce session-fixation risk.
            request.getSession(true);
            request.changeSessionId();
            HttpSession session = request.getSession(false);
            session.setAttribute("adminLoggedIn", true);
            session.setAttribute("adminEmail", adminEmail.trim());
            return "redirect:/admin/dashboard";
        }

        model.addAttribute("error", "Invalid admin email or password.");
        return "admin/login";
    }

    @PostMapping("/admin/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        session.invalidate();
        redirectAttributes.addFlashAttribute("success", "Admin logged out successfully.");
        return "redirect:/admin/login";
    }
}
