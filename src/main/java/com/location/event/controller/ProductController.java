package com.location.event.controller;

import com.location.event.entity.Product;
import com.location.event.service.CategoryService;
import com.location.event.service.FileService;
import com.location.event.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final FileService fileService;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("products", productService.getFeaturedProducts(6));
        return "index";
    }

    @GetMapping("/products")
    public String allProducts(
            @RequestParam(value = "category", required = false) Long categoryId,
            @RequestParam(value = "search", required = false) String search,
            Model model) {
        if (categoryId != null) {
            model.addAttribute("products", productService.getByCategory(categoryId));
            model.addAttribute("categoryId", categoryId);
            model.addAttribute("categoryName", categoryService.getById(categoryId).getName());
        } else if (search != null && !search.isEmpty()) {
            model.addAttribute("products", productService.searchProducts(search));
            model.addAttribute("search", search);
        } else {
            model.addAttribute("products", productService.getAllProducts());
        }
        model.addAttribute("categories", categoryService.getAll());
        return "products";
    }

    @GetMapping("/add")
    public String addProductForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories",categoryService.getAll());
        return "product-form";
    }

    @PostMapping("/save")
    public String saveProduct(@ModelAttribute Product product,
                              @RequestParam(value = "file", required = false) MultipartFile file) {

        if (file != null && !file.isEmpty()) {
            String filename = fileService.saveFile(file);
            product.setImage(filename);
        }

        productService.save(product);

        return "redirect:/";
    }

    @GetMapping("/delete/{id}")
    public String deleteProduct(@PathVariable Long id){
        productService.delete(id);
        return "redirect:/";
    }
    
    @GetMapping("/edit/{id}")
    public String editProduct(@PathVariable Long id, Model model){
        Product product = productService.getById(id);
        model.addAttribute("product", product);
        model.addAttribute("categories", categoryService.getAll());
        return "product-form";
    }

    @GetMapping("/p/{id}")
    public String productDetail(@PathVariable Long id, Model model) {
        Product product = productService.getById(id);
        if (product == null) {
            return "redirect:/products";
        }
        model.addAttribute("product", product);
        return "product";
    }
}