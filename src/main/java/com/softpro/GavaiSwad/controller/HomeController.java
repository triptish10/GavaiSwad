package com.softpro.GavaiSwad.controller;

import com.softpro.GavaiSwad.model.entity.Product;
import com.softpro.GavaiSwad.service.ProductService;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {
    private final ProductService productService;

    public HomeController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("products", productService.getAll());
        return "customer/home";
    }

    @GetMapping("/products")
    public String searchProducts(@RequestParam(name="keyword", required=false) String keyword,
                                 Model model) {
        List<Product> results = productService.searchProducts(keyword);
        model.addAttribute("products", results);
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        return "customer/products";
    }

    @GetMapping("/product/{id}")
    public String productDetails(@PathVariable Integer id, Model model) {
        Product product = productService.getById(id);
        if (product == null) return "redirect:/";
        model.addAttribute("product", product);
        return "customer/product-details";
    }
}
