package com.location.event.controller;

import com.location.event.entity.Notification;
import com.location.event.entity.Product;
import com.location.event.entity.Reservation;
import com.location.event.entity.User;
import com.location.event.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
@Slf4j
public class CustomerController {

    private final ProductService productService;
    private final ReservationService reservationService;
    private final UserService userService;
    private final FileService fileService;
    private final NotificationService notificationService;
    private final DeliveryService deliveryService;
    private final ReservationManagementService reservationManagementService;
    private final StripeService stripeService;
    private final EmailService emailService;

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userService.findByEmail(email);
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        User user = getCurrentUser();
        List<Reservation> reservations = reservationService.getByUser(user);
        
        long pending = reservations.stream().filter(r -> r.getStatus() == Reservation.ReservationStatus.PENDING).count();
        long paid = reservations.stream().filter(r -> r.getStatus() == Reservation.ReservationStatus.PAID).count();
        long returned = reservations.stream().filter(r -> r.getStatus() == Reservation.ReservationStatus.RETURNED).count();
        
        model.addAttribute("totalReservations", reservations.size());
        model.addAttribute("pendingReservations", pending);
        model.addAttribute("paidReservations", paid);
        model.addAttribute("returnedReservations", returned);
        model.addAttribute("user", user);
        
        return "dashboard";
    }

    @GetMapping("/reservations")
    public String myReservations(@RequestParam(value = "filter", required = false) String filter,
                                @RequestParam(value = "pay", required = false) String pay,
                                Model model) {
        User user = getCurrentUser();
        var reservations = reservationService.getByUser(user);
        
        if (filter != null && !filter.isEmpty()) {
            reservations = reservations.stream()
                .filter(r -> r.getStatus() != null && r.getStatus().name().equals(filter))
                .collect(Collectors.toList());
            model.addAttribute("filter", filter);
        }
        
        if ("true".equals(pay)) {
            var pendingRes = reservations.stream()
                .filter(r -> r.getStatus() == Reservation.ReservationStatus.PENDING)
                .filter(r -> r.getPaymentType() == Reservation.PaymentType.CARD_BANCAIRE)
                .sorted((a, b) -> Long.compare(b.getId(), a.getId()))
                .findFirst();
            
            if (pendingRes.isPresent()) {
                var res = pendingRes.get();
                log.info("PAIEMENT - reservationId={}, totalPrice={}, product={}, qty={}, days={}", 
                    res.getId(), res.getTotalPrice(), res.getProduct().getName(), 
                    res.getQuantity(), res.getTotalDays());
                return "redirect:/stripe-pay/" + res.getId();
            }
        }
        
        model.addAttribute("reservations", reservations);
        model.addAttribute("currentUser", user);
        return "my-reservations";
    }

    @GetMapping("/profile")
    public String profile(Model model) {
        User user = getCurrentUser();
        model.addAttribute("user", user);
        return "profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@ModelAttribute User user, 
                              @RequestParam(value = "file", required = false) MultipartFile file) {
        User currentUser = getCurrentUser();
        
        if (file != null && !file.isEmpty()) {
            String filename = fileService.saveFile(file);
            currentUser.setPhoto(filename);
        }
        
        currentUser.setName(user.getName());
        currentUser.setPhone(user.getPhone());
        currentUser.setAddress(user.getAddress());
        currentUser.setCity(user.getCity());
        
        userService.saveUser(currentUser);
        
        return "redirect:/dashboard";
    }

    @GetMapping("/reserve/{productId}")
    public String reserveForm(@PathVariable Long productId, Model model) {
        User user = getCurrentUser();
        Product product = productService.getById(productId);
        if (product == null) {
            return "redirect:/products";
        }
        if (product.getAvailableQuantity() <= 0) {
            return "redirect:/products?error=unavailable";
        }
        Reservation reservation = new Reservation();
        reservation.setProduct(product);
        
        boolean deliveryAvailable = deliveryService.isDeliveryAvailable(user);
        double deliveryFee = deliveryService.getDeliveryFee(user);
        double pricePerDay = product.getDisplayPrice() != null ? product.getDisplayPrice() : product.getPrice();
        
        model.addAttribute("reservation", reservation);
        model.addAttribute("products", java.util.Arrays.asList(product));
        model.addAttribute("pricePerDay", pricePerDay);
        model.addAttribute("total", pricePerDay);
        model.addAttribute("cartItemsStr", productId.toString());
        model.addAttribute("quantitiesStr", "1");
        model.addAttribute("availableQuantity", product.getAvailableQuantity());
        model.addAttribute("deliveryAvailable", deliveryAvailable);
        model.addAttribute("deliveryFee", deliveryFee);
        model.addAttribute("isSingleProduct", true);
        
        return "reserve";
    }

    @GetMapping("/reserve")
    public String reserveStart(Model model, HttpSession session) {
        List<Long> cartItems = (List<Long>) session.getAttribute("cart");
        
        if (cartItems == null || cartItems.isEmpty()) {
            return "redirect:/cart";
        }
        
        User user = getCurrentUser();
        List<Product> products = new java.util.ArrayList<>();
        double total = 0;
        StringBuilder cartIds = new StringBuilder();
        StringBuilder quantities = new StringBuilder();
        StringBuilder availQuantities = new StringBuilder();
        
        for (int i = 0; i < cartItems.size(); i++) {
            Long id = cartItems.get(i);
            Product p = productService.getById(id);
            if (p != null) {
                products.add(p);
                double price = p.getDisplayPrice() != null ? p.getDisplayPrice() : p.getPrice();
                total += price;
                if (i > 0) {
                    cartIds.append(",");
                    quantities.append(",");
                    availQuantities.append(",");
                }
                cartIds.append(id);
                quantities.append("1");
                availQuantities.append(p.getAvailableQuantity());
            }
        }
        
        boolean deliveryAvailable = deliveryService.isDeliveryAvailable(user);
        Reservation reservation = new Reservation();
        model.addAttribute("reservation", reservation);
        model.addAttribute("products", products);
        model.addAttribute("total", total);
        model.addAttribute("cartItemsStr", cartIds.toString());
        model.addAttribute("quantitiesStr", quantities.toString());
        model.addAttribute("availableQuantitiesStr", availQuantities.toString());
        model.addAttribute("deliveryAvailable", deliveryAvailable);
        model.addAttribute("deliveryFee", deliveryService.getDeliveryFee(user));
        model.addAttribute("isSingleProduct", false);
        
        return "reserve";
    }

    @PostMapping("/reserve")
    public String saveReservation(@ModelAttribute Reservation reservation,
                               @RequestParam(value = "cartItems", required = false) String cartItemsStr,
                               @RequestParam(value = "quantities", required = false, defaultValue = "1") String quantitiesStr,
                               HttpSession session) {
        User user = getCurrentUser();
        
        List<Long> cartItems;
        List<Integer> quantities = new java.util.ArrayList<>();
        
        if (cartItemsStr != null && !cartItemsStr.isEmpty()) {
            cartItems = new java.util.ArrayList<>();
            for (String s : cartItemsStr.split(",")) {
                try {
                    cartItems.add(Long.parseLong(s.trim()));
                } catch (NumberFormatException e) {
                }
            }
            
            if (quantitiesStr != null && !quantitiesStr.isEmpty()) {
                for (String s : quantitiesStr.split(",")) {
                    try {
                        quantities.add(Integer.parseInt(s.trim()));
                    } catch (NumberFormatException e) {
                        quantities.add(1);
                    }
                }
            } else {
                for (int i = 0; i < cartItems.size(); i++) {
                    quantities.add(1);
                }
            }
        } else {
            cartItems = (List<Long>) session.getAttribute("cart");
            if (cartItems == null || cartItems.isEmpty()) {
                return "redirect:/cart";
            }
            List<Integer> cartQuantities = (List<Integer>) session.getAttribute("cartQuantities");
            if (cartQuantities != null) {
                quantities = cartQuantities;
            } else {
                quantities = new java.util.ArrayList<>();
                for (int i = 0; i < cartItems.size(); i++) {
                    quantities.add(1);
                }
            }
        }
        
        if (cartItems == null || cartItems.isEmpty()) {
            return "redirect:/cart";
        }
        
        Reservation.PaymentType paymentType = reservation.getPaymentType();
        boolean isCardBancaire = paymentType == Reservation.PaymentType.CARD_BANCAIRE;
        boolean isPickup = paymentType == Reservation.PaymentType.PICKUP;
        
        List<Long> createdReservationIds = new java.util.ArrayList<>();
        
        for (int i = 0; i < cartItems.size(); i++) {
            Long productId = cartItems.get(i);
            Product product = productService.getById(productId);
            if (product != null) {
                Integer qty = (i < quantities.size()) ? quantities.get(i) : 1;
                if (qty == null || qty <= 0) qty = 1;
                
                log.info("SAVE - product={}, qty={}, startDate={}, endDate={}, delivery={}, paymentType={}", 
                    product.getName(), qty, reservation.getStartDate(), reservation.getEndDate(), reservation.getDelivery(), paymentType);
                
                Reservation res = new Reservation();
                res.setProduct(product);
                res.setUser(user);
                res.setStartDate(reservation.getStartDate());
                res.setEndDate(reservation.getEndDate());
                res.setDelivery(reservation.getDelivery());
                res.setDeliveryAddress(reservation.getDeliveryAddress());
                res.setPaymentType(paymentType);
                res.setQuantity(qty);
                
                if (Boolean.TRUE.equals(reservation.getDelivery())) {
                    res.setDeliveryFee(deliveryService.getDeliveryFee(user));
                }
                
                if (isPickup) {
                    Reservation saved = reservationService.saveWithNotification(res, true);
                    createdReservationIds.add(saved.getId());
                } else if (isCardBancaire) {
                    Reservation saved = reservationService.save(res);
                    createdReservationIds.add(saved.getId());
                } else {
                    Reservation saved = reservationService.saveWithNotification(res, true);
                    createdReservationIds.add(saved.getId());
                }
            }
        }
        
        session.removeAttribute("cart");
        session.removeAttribute("cartQuantities");
        session.removeAttribute("cartCount");
        
        if (isCardBancaire) {
            session.setAttribute("pendingReservationIds", createdReservationIds);
            return "redirect:/stripe-pay/cart";
        }
        
        return "redirect:/reservations";
    }

    @GetMapping("/reservation/cancel/{id}")
    public String cancelReservation(@PathVariable Long id) {
        User user = getCurrentUser();
        Reservation reservation = reservationService.getById(id);
        
        if (reservation != null && reservation.getUser().getId().equals(user.getId())) {
            reservationService.cancelReservation(id);
        }
        
        return "redirect:/reservations";
    }

    @GetMapping("/reservation/delete/{id}")
    public String deleteReservation(@PathVariable Long id) {
        User user = getCurrentUser();
        Reservation reservation = reservationService.getById(id);
        
        if (reservation != null && reservation.getUser().getId().equals(user.getId())) {
            if (reservation.getStatus() == Reservation.ReservationStatus.CANCELLED 
                || reservation.getStatus() == Reservation.ReservationStatus.RETURNED) {
                reservationService.deleteReservation(id);
                
                notificationService.create(
                    user,
                    "Réservation supprimée",
                    "Votre réservation pour " + reservation.getProduct().getName() + " a été supprimée.",
                    Notification.TYPE_CANCELLATION
                );
            }
        }
        
        return "redirect:/reservations";
    }

    @GetMapping("/admin/reservation/cancel/{id}")
    public String cancelByAdmin(@PathVariable Long id) {
        reservationManagementService.cancelReservation(id);
        return "redirect:/admin/reservations";
    }

    @GetMapping("/notifications")
    public String notifications(Model model) {
        return "notifications";
    }

}
