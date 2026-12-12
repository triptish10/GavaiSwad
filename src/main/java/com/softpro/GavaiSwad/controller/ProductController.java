package com.softpro.GavaiSwad.controller;

import com.softpro.GavaiSwad.model.entity.Brand;
import com.softpro.GavaiSwad.model.entity.Category;
import com.softpro.GavaiSwad.model.entity.Product;
import com.softpro.GavaiSwad.service.BrandService;
import com.softpro.GavaiSwad.service.CategoryService;
import com.softpro.GavaiSwad.service.ProductService;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/product")
public class ProductController {
    private final ProductService productService;
    private final CategoryService categoryService;
    private final BrandService brandService;

    @Value("${app.upload.dir:src/main/resources/static/uploads}")
    private String uploadDirectory;

    public ProductController(ProductService productService, CategoryService categoryService, BrandService brandService) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.brandService = brandService;
    }

    @GetMapping("/add")
    public String addProduct(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryService.getAll());
        model.addAttribute("brands", brandService.getAll());
        return "admin/product/add";
    }

    @GetMapping("/show")
    public String showProduct(Model model) {
        model.addAttribute("list", productService.getAll());
        return "admin/product/show";
    }

    @PostMapping("/save")
    public String saveProduct(@ModelAttribute Product product,
                              @RequestParam(name="smallImage", required=false) MultipartFile smallImage,
                              @RequestParam(name="largeImage", required=false) MultipartFile largeImage,
                              RedirectAttributes flash) {
        try {
            product.setCategory(resolveCategory(product));
            product.setBrand(resolveBrand(product));
            product.setProductImageSm(storeImage(smallImage));
            product.setProductImageLg(storeImage(largeImage));
            if (product.getProductStatus() == null || product.getProductStatus().isBlank()) product.setProductStatus("Active");
            validateProduct(product);
            productService.save(product);
            flash.addFlashAttribute("success", "Product added successfully.");
        } catch (IllegalArgumentException | IOException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
            return "redirect:/admin/product/add";
        }
        return "redirect:/admin/product/show";
    }

    @GetMapping("/edit/{id}")
    public String editProduct(@PathVariable Integer id, Model model) {
        Product product = productService.getById(id);
        if (product == null) return "redirect:/admin/product/show";
        model.addAttribute("product", product);
        model.addAttribute("categories", categoryService.getAll());
        model.addAttribute("brands", brandService.getAll());
        return "admin/product/edit";
    }

    @PostMapping("/update")
    public String updateProduct(@ModelAttribute Product submitted,
                                @RequestParam(name="smallImage", required=false) MultipartFile smallImage,
                                @RequestParam(name="largeImage", required=false) MultipartFile largeImage,
                                RedirectAttributes flash) {
        Product existing = productService.getById(submitted.getProductId());
        if (existing == null) {
            flash.addFlashAttribute("error", "Product not found.");
            return "redirect:/admin/product/show";
        }
        try {
            submitted.setCategory(resolveCategory(submitted));
            submitted.setBrand(resolveBrand(submitted));
            submitted.setProductImageSm(isEmpty(smallImage) ? existing.getProductImageSm() : storeImage(smallImage));
            submitted.setProductImageLg(isEmpty(largeImage) ? existing.getProductImageLg() : storeImage(largeImage));
            validateProduct(submitted);
            productService.save(submitted);
            flash.addFlashAttribute("success", "Product updated successfully.");
        } catch (IllegalArgumentException | IOException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
            return "redirect:/admin/product/edit/" + submitted.getProductId();
        }
        return "redirect:/admin/product/show";
    }

    @PostMapping("/delete/{id}")
    public String deleteProduct(@PathVariable Integer id, RedirectAttributes flash) {
        try {
            productService.delete(id);
            flash.addFlashAttribute("success", "Product deleted successfully.");
        } catch (DataIntegrityViolationException ex) {
            flash.addFlashAttribute("error", "This product is referenced by an order or cart and cannot be deleted.");
        }
        return "redirect:/admin/product/show";
    }

    private Category resolveCategory(Product product) {
        if (product.getCategory() == null || product.getCategory().getCatId() == null)
            throw new IllegalArgumentException("Please select a category.");
        Category value = categoryService.getById(product.getCategory().getCatId());
        if (value == null) throw new IllegalArgumentException("Selected category was not found.");
        return value;
    }

    private Brand resolveBrand(Product product) {
        if (product.getBrand() == null || product.getBrand().getBrandId() == null)
            throw new IllegalArgumentException("Please select a brand.");
        Brand value = brandService.getById(product.getBrand().getBrandId());
        if (value == null) throw new IllegalArgumentException("Selected brand was not found.");
        return value;
    }

    private void validateProduct(Product product) {
        if (product.getProductName() == null || product.getProductName().isBlank())
            throw new IllegalArgumentException("Product name is required.");
        if (product.getProductSellingPrice() == null || product.getProductSellingPrice() < 0)
            throw new IllegalArgumentException("Selling price must be zero or greater.");
        if (product.getProductQty() == null || product.getProductQty() < 0)
            throw new IllegalArgumentException("Stock quantity must be zero or greater.");
        if (product.getProductStatus() == null || !java.util.Set.of("Active", "Inactive").contains(product.getProductStatus()))
            throw new IllegalArgumentException("Please select a valid product status.");
    }

    private boolean isEmpty(MultipartFile file) { return file == null || file.isEmpty(); }

    private String storeImage(MultipartFile file) throws IOException {
        if (isEmpty(file)) return null;
        String contentType = file.getContentType();
        if (contentType == null || !java.util.Set.of("image/jpeg", "image/png", "image/webp").contains(contentType.toLowerCase(Locale.ROOT)))
            throw new IllegalArgumentException("Only JPG, PNG or WEBP images are allowed.");
        String original = file.getOriginalFilename() == null ? "image" : Paths.get(file.getOriginalFilename()).getFileName().toString();
        String extension = "";
        int dot = original.lastIndexOf('.');
        if (dot >= 0) extension = original.substring(dot).toLowerCase(Locale.ROOT);
        if (!java.util.Set.of(".jpg", ".jpeg", ".png", ".webp").contains(extension))
            throw new IllegalArgumentException("Unsupported image extension.");
        Path directory = Paths.get(uploadDirectory).toAbsolutePath().normalize();
        Files.createDirectories(directory);
        String fileName = UUID.randomUUID() + extension;
        Path destination = directory.resolve(fileName).normalize();
        if (!destination.startsWith(directory)) throw new IllegalArgumentException("Invalid upload path.");
        try (var input = file.getInputStream()) {
            Files.copy(input, destination);
        }
        return fileName;
    }
}
