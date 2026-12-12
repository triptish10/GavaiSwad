package com.softpro.GavaiSwad.controller;

import com.softpro.GavaiSwad.service.BrandService;
import com.softpro.GavaiSwad.service.CategoryService;
import com.softpro.GavaiSwad.service.OrderService;
import com.softpro.GavaiSwad.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminDashboardController {
    private final CategoryService categoryService;
    private final BrandService brandService;
    private final ProductService productService;
    private final OrderService orderService;

    public AdminDashboardController(CategoryService categoryService,
                                    BrandService brandService,
                                    ProductService productService,
                                    OrderService orderService) {
        this.categoryService = categoryService;
        this.brandService = brandService;
        this.productService = productService;
        this.orderService = orderService;
    }

    @GetMapping("/admin/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("categoryCount", categoryService.count());
        model.addAttribute("brandCount", brandService.count());
        model.addAttribute("productCount", productService.count());
        model.addAttribute("orderCount", orderService.count());
        return "admin/dashboard";
    }
}
