package com.location.event.controller;

import com.location.event.entity.User;
import com.location.event.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
@Slf4j
public class AuthController {
    private final UserService userService;
    @GetMapping("/register")
    public String registerForm(Model model){
        log.info("GET /register");
        model.addAttribute("user", new User());
        return "register";
    }
    @PostMapping("/register")
    public String register(@ModelAttribute User user, @RequestParam(value = "cgu", required = false) String cgu){
        log.info("POST /register");
        if (cgu == null) {
            return "redirect:/register?error=cgu";
        }
        userService.register(user);
        return "redirect:/login?registered";
    }
    @GetMapping("/login")
    public String loginPage(Model model){
        log.info("GET /login - returning login template");
        return "login";
    }
}
