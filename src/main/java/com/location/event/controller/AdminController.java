package com.location.event.controller;

import com.location.event.entity.Product;
import com.location.event.entity.Reservation;
import com.location.event.service.AdminService;
import com.location.event.service.CategoryService;
import com.location.event.service.FileService;
import com.location.event.service.ReservationManagementService;
import com.location.event.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final ReviewService reviewService;
    private final ReservationManagementService reservationManagementService;
    private final CategoryService categoryService;
    private final FileService fileService;
    private final com.location.event.service.UserService userService;
    private final com.location.event.service.ProductService productService;

    @GetMapping("/admin")
    public String dashboard(Model model) {
        model.addAttribute("totalProducts", adminService.getTotalProducts());
        model.addAttribute("totalUsers", adminService.getTotalUsers());
        model.addAttribute("totalReservations", adminService.getTotalReservations());
        model.addAttribute("totalCategories", categoryService.getAll().size());
        model.addAttribute("productsOnSale", productService.getProductsOnSale());
        model.addAttribute("totalRevenue", adminService.getTotalRevenue());
        model.addAttribute("monthlyRevenue", adminService.getMonthlyRevenue());
        model.addAttribute("todayRevenue", adminService.getTodayRevenue());
        return "admin-dashboard";
    }

    @GetMapping("/admin/products")
    public String manageProducts(Model model,
            @RequestParam(value = "q", required = false) String search,
            @RequestParam(value = "success", required = false) Boolean success) {
        if (success != null && success) {
            model.addAttribute("message", "Produit enregistré avec succès");
        }
        if (search != null && !search.isEmpty()) {
            model.addAttribute("products", adminService.searchProducts(search));
            model.addAttribute("search", search);
        } else {
            model.addAttribute("products", adminService.getAllProducts());
        }
        return "admin-products";
    }

    @GetMapping("/admin/product/add")
    public String addProduct(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryService.getAll());
        return "product-form";
    }

    @GetMapping("/admin/product/edit/{id}")
    public String editProduct(@PathVariable Long id, Model model) {
        Product product = adminService.getProduct(id);
        model.addAttribute("product", product);
        model.addAttribute("categories", categoryService.getAll());
        return "product-form";
    }

    @PostMapping("/admin/product/save")
    public String saveProduct(@ModelAttribute Product product,
            @RequestParam(value = "categoryId", required = false) Long categoryId,
            @RequestParam(value = "file", required = false) MultipartFile file) {
        boolean isNew = product.getId() == null;
        
        if (categoryId != null) {
            product.setCategory(categoryService.getById(categoryId));
        }
        if (file != null && !file.isEmpty()) {
            String filename = fileService.saveFile(file);
            product.setImage(filename);
        }
        adminService.saveProduct(product);
        
        if (isNew) {
            userService.notifyNewProduct(product);
        }
        
        return "redirect:/admin/products?success";
    }

    @GetMapping("/admin/users")
    public String manageUsers(Model model,
            @RequestParam(value = "q", required = false) String search) {
        if (search != null && !search.isEmpty()) {
            model.addAttribute("users", adminService.searchUsers(search));
            model.addAttribute("search", search);
        } else {
            model.addAttribute("users", adminService.getAllUsers());
        }
        return "admin-users";
    }

    @GetMapping("/admin/reservations")
    public String manageReservations(@RequestParam(value = "filter", required = false) String filter, Model model) {
        List<Reservation> reservations = adminService.getAllReservations();
        
        if (reservations == null) {
            reservations = new java.util.ArrayList<>();
        }
        
        if (filter != null && !filter.isEmpty()) {
            final String statusFilter = filter;
            reservations = reservations.stream()
                .filter(r -> r.getStatus() != null && r.getStatus().name().equals(statusFilter))
                .collect(Collectors.toList());
            model.addAttribute("filter", filter);
        }
        
        model.addAttribute("reservations", reservations);
        return "admin-reservations";
    }

    @GetMapping("/admin/reviews")
    public String manageReviews(Model model) {
        model.addAttribute("reviews", reviewService.getAllReviews());
        return "admin-reviews";
    }

    @GetMapping("/admin/categories")
    public String manageCategories(Model model) {
        model.addAttribute("categories", categoryService.getAll());
        return "admin-categories";
    }

    @GetMapping("/admin/category/add")
    public String addCategory(Model model) {
        model.addAttribute("category", new com.location.event.entity.Category());
        return "add-category";
    }

    @GetMapping("/admin/category/edit/{id}")
    public String editCategory(@PathVariable Long id, Model model) {
        com.location.event.entity.Category category = categoryService.getById(id);
        model.addAttribute("category", category);
        return "add-category";
    }

    @PostMapping("/admin/category/save")
    public String saveCategory(@ModelAttribute com.location.event.entity.Category category,
            @RequestParam(value = "file", required = false) MultipartFile file) {
        if (file != null && !file.isEmpty()) {
            String filename = fileService.saveFile(file);
            category.setImage(filename);
        }
        categoryService.save(category);
        return "redirect:/admin/categories?success";
    }

    @GetMapping("/admin/category/delete/{id}")
    public String deleteCategory(@PathVariable Long id) {
        categoryService.delete(id);
        return "redirect:/admin/categories";
    }

    @GetMapping("/admin/reservation/markPaid/{id}")
    public String markPaid(@PathVariable Long id) {
        reservationManagementService.markAsPaid(id);
        return "redirect:/admin/reservations";
    }

    @GetMapping("/admin/reservation/markReturned/{id}")
    public String markReturned(@PathVariable Long id) {
        reservationManagementService.markAsReturned(id);
        return "redirect:/admin/reservations";
    }

    @PostMapping("/admin/reservation/setstatus")
    public String setReservationStatus(@RequestParam Long id, @RequestParam String status) {
        adminService.updateReservationStatus(id, status);
        return "redirect:/admin/reservations";
    }

    @PostMapping("/admin/review/reply")
    public String replyReview(@RequestParam Long id, @RequestParam String reply) {
        reviewService.reply(id, reply);
        return "redirect:/admin/reviews";
    }

    @GetMapping("/admin/product/delete/{id}")
    public String deleteProduct(@PathVariable Long id) {
        adminService.deleteProduct(id);
        return "redirect:/admin/products";
    }

    @GetMapping("/admin/user/delete/{id}")
    public String deleteUser(@PathVariable Long id) {
        adminService.deleteUser(id);
        return "redirect:/admin/users";
    }

    @PostMapping("/admin/user/block/{id}")
    public String blockUser(@PathVariable Long id, @RequestParam String reason) {
        userService.blockUser(id, reason);
        return "redirect:/admin/users";
    }

    @PostMapping("/admin/user/unblock/{id}")
    public String unblockUser(@PathVariable Long id) {
        userService.unblockUser(id);
        return "redirect:/admin/users";
    }
}