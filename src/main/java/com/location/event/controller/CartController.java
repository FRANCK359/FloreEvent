package com.location.event.controller;

import com.location.event.entity.Product;
import com.location.event.service.ProductService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class CartController {

    private final ProductService productService;

    private static final int CART_COOKIE_MAX_AGE = 60 * 60 * 24 * 30;

    @GetMapping("/cart")
    public String cart(Model model, HttpSession session, HttpServletRequest request) {
        List<Long> cartItems = getCartFromSessionOrCookie(session, request);
        
        List<Product> products = new ArrayList<>();
        double total = 0;
        
        for (Long id : cartItems) {
            Product p = productService.getById(id);
            if (p != null) {
                products.add(p);
                Double price = p.getDisplayPrice() != null ? p.getDisplayPrice() : p.getPrice();
                total += price;
            }
        }
        
        model.addAttribute("products", products);
        model.addAttribute("total", total);
        model.addAttribute("count", products.size());
        
        return "cart";
    }

    @GetMapping("/cart/add/{productId}")
    public String addToCart(@PathVariable Long productId, HttpSession session, 
                           HttpServletResponse response, HttpServletRequest request) {
        List<Long> cartItems = getCartFromSessionOrCookie(session, request);
        
        if (!cartItems.contains(productId)) {
            cartItems.add(productId);
            saveCartToCookie(response, cartItems);
            session.setAttribute("cart", cartItems);
        }
        
        session.setAttribute("cartCount", cartItems.size());
        
        return "redirect:/cart";
    }

    @GetMapping("/cart/remove/{productId}")
    public String removeFromCart(@PathVariable Long productId, HttpSession session, 
                              HttpServletResponse response, HttpServletRequest request) {
        List<Long> cartItems = getCartFromSessionOrCookie(session, request);
        
        cartItems.remove(productId);
        saveCartToCookie(response, cartItems);
        session.setAttribute("cart", cartItems);
        session.setAttribute("cartCount", cartItems.size());
        
        return "redirect:/cart";
    }

    @GetMapping("/cart/clear")
    public String clearCart(HttpSession session, HttpServletResponse response) {
        saveCartToCookie(response, new ArrayList<>());
        session.setAttribute("cart", new ArrayList<>());
        session.setAttribute("cartCount", 0);
        
        return "redirect:/cart";
    }

    private List<Long> getCartFromSessionOrCookie(HttpSession session, HttpServletRequest request) {
        List<Long> cartItems = (List<Long>) session.getAttribute("cart");
        if (cartItems == null) {
            cartItems = new ArrayList<>();
            Cookie cookie = findCartCookie(request);
            if (cookie != null && cookie.getValue() != null && !cookie.getValue().isEmpty()) {
                try {
                    String decodedValue = URLDecoder.decode(cookie.getValue(), StandardCharsets.UTF_8);
                    cartItems = Arrays.stream(decodedValue.split(","))
                        .map(s -> {
                            try { return Long.parseLong(s.trim()); }
                            catch (NumberFormatException e) { return null; }
                        })
                        .filter(id -> id != null)
                        .collect(Collectors.toList());
                } catch (Exception e) {
                    cartItems = new ArrayList<>();
                }
            }
            session.setAttribute("cart", cartItems);
        }
        return cartItems;
    }

    private Cookie findCartCookie(HttpServletRequest request) {
        if (request == null) return null;
        Cookie[] cookies = request.getCookies();
        if (cookies == null) return null;
        
        for (Cookie cookie : cookies) {
            if ("cart".equals(cookie.getName())) {
                return cookie;
            }
        }
        return null;
    }

    private void saveCartToCookie(HttpServletResponse response, List<Long> cartItems) {
        String value = cartItems.stream()
            .map(String::valueOf)
            .collect(Collectors.joining(","));
        
        String encodedValue = URLEncoder.encode(value, StandardCharsets.UTF_8);
        
        Cookie cookie = new Cookie("cart", encodedValue);
        cookie.setPath("/");
        cookie.setMaxAge(CART_COOKIE_MAX_AGE);
        cookie.setHttpOnly(false);
        cookie.setAttribute("SameSite", "Lax");
        response.addCookie(cookie);
    }
}