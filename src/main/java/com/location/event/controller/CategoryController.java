package com.location.event.controller;

import com.location.event.entity.Category;
import com.location.event.service.CategoryService;
import com.location.event.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;
    private final FileService fileService;

    @GetMapping("/categories")
    public String categories(Model model) {
        model.addAttribute("categories", categoryService.getAll());
        return "categories";
    }

    @GetMapping("/categories/add")
    public String addForm(Model model) {
        model.addAttribute("category", new Category());
        return "add-category";
    }

    @PostMapping("/categories/save")
    public String save(@ModelAttribute Category category,
                      @RequestParam(value = "file", required = false) MultipartFile file) {

        if (file != null && !file.isEmpty()) {
            String filename = fileService.saveFile(file);
            category.setImage(filename);
        }

        categoryService.save(category);
        return "redirect:/categories";
    }

    @GetMapping("/categories/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        Category category = categoryService.getById(id);
        model.addAttribute("category", category);
        return "add-category";
    }

    @GetMapping("/categories/delete/{id}")
    public String delete(@PathVariable Long id) {
        categoryService.delete(id);
        return "redirect:/categories";
    }
}