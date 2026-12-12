package com.softpro.GavaiSwad.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.softpro.GavaiSwad.model.entity.Category;
import com.softpro.GavaiSwad.service.CategoryService;

@Controller
@RequestMapping("/admin/category")
public class AppController {

    @Autowired
    private CategoryService service;

    // Open Add Category Page
    @GetMapping("/add")
    public String addCategory(Model model) {

        model.addAttribute("category", new Category());

        return "admin/category/add";
    }

    // Save Category
    @PostMapping("/save")
    public String saveCategory(@ModelAttribute Category category) {

        service.save(category);

        return "redirect:/admin/category/show";
    }

    // Show All Categories
    @GetMapping("/show")
    public String showCategory(Model model) {

        model.addAttribute("list", service.getAll());

        return "admin/category/show";
    }

    // Open Edit Page
    @GetMapping("/edit/{id}")
    public String editCategory(@PathVariable Integer id, Model model) {

        Category category = service.getById(id);

        model.addAttribute("category", category);

        return "admin/category/edit";
    }

    // Update Category
    @PostMapping("/update")
    public String updateCategory(@ModelAttribute Category category) {

        service.save(category);

        return "redirect:/admin/category/show";
    }

    // Delete Category
    @PostMapping("/delete/{id}")
    public String deleteCategory(@PathVariable Integer id, RedirectAttributes flash) {
        try {
            service.delete(id);
            flash.addFlashAttribute("success", "Category deleted successfully.");
        } catch (DataIntegrityViolationException ex) {
            flash.addFlashAttribute("error", "This category is linked to products and cannot be deleted.");
        }
        return "redirect:/admin/category/show";
    }
    


}