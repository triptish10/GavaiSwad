package com.softpro.GavaiSwad.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.softpro.GavaiSwad.model.entity.Brand;
import com.softpro.GavaiSwad.service.BrandService;

@Controller
@RequestMapping("/admin/brand")
public class BrandController {

    @Autowired
    private BrandService service;

    @GetMapping("/add")
    public String addBrand(Model model) {
        model.addAttribute("brand", new Brand());
        return "admin/brand/add";
    }

    @PostMapping("/save")
    public String saveBrand(@ModelAttribute Brand brand) {
        service.save(brand);
        return "redirect:/admin/brand/show";
    }

    @GetMapping("/show")
    public String showBrand(Model model) {
        model.addAttribute("list", service.getAll());
        return "admin/brand/show";
    }

    @GetMapping("/edit/{id}")
    public String editBrand(@PathVariable Integer id, Model model) {
        model.addAttribute("brand", service.getById(id));
        return "admin/brand/edit";
    }

    @PostMapping("/update")
    public String updateBrand(@ModelAttribute Brand brand) {
        service.save(brand);
        return "redirect:/admin/brand/show";
    }

    @PostMapping("/delete/{id}")
    public String deleteBrand(@PathVariable Integer id, RedirectAttributes flash) {
        try {
            service.delete(id);
            flash.addFlashAttribute("success", "Brand deleted successfully.");
        } catch (DataIntegrityViolationException ex) {
            flash.addFlashAttribute("error", "This brand is linked to products and cannot be deleted.");
        }
        return "redirect:/admin/brand/show";
    }
}