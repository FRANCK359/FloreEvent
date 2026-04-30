package com.location.event.controller;

import com.location.event.entity.User;
import com.location.event.service.EmailService;
import com.location.event.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
public class ForgotPasswordController {

    private final UserService userService;
    private final EmailService emailService;

    @GetMapping("/forgot-password")
    public String showForgotPasswordForm() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String processForgotPassword(@RequestParam String email, Model model) {
        User user = userService.findByEmail(email);
        
        if (user != null) {
            String resetToken = ((com.location.event.service.impl.UserServiceImpl) userService).generateResetToken(user);
            String resetLink = "http://localhost:8080/reset-password?token=" + resetToken;
            
            emailService.sendPasswordResetEmail(
                user.getEmail(),
                user.getName(),
                resetLink
            );
        }
        
        model.addAttribute("message", "Si un compte existe avec cet email, vous recevrez un lien de réinitialisation.");
        return "forgot-password";
    }

    @GetMapping("/reset-password")
    public String showResetPasswordForm(@RequestParam String token, Model model) {
        User user = userService.findByResetToken(token);
        
        if (user == null || user.getResetTokenExpiry() == null || 
            user.getResetTokenExpiry().isBefore(java.time.LocalDateTime.now())) {
            model.addAttribute("error", "Le lien de réinitialisation est invalide ou a expiré.");
            return "redirect:/login?error";
        }
        
        model.addAttribute("token", token);
        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String processResetPassword(@RequestParam String token, 
                                       @RequestParam String password,
                                       @RequestParam String confirmPassword,
                                       Model model) {
        User user = userService.findByResetToken(token);
        
        if (user == null) {
            return "redirect:/login";
        }
        
        if (!password.equals(confirmPassword)) {
            model.addAttribute("token", token);
            model.addAttribute("error", "Les mots de passe ne correspondent pas.");
            return "reset-password";
        }
        
        if (password.length() < 6) {
            model.addAttribute("token", token);
            model.addAttribute("error", "Le mot de passe doit contenir au moins 6 caractères.");
            return "reset-password";
        }
        
        userService.updatePassword(user, password);
        model.addAttribute("success", "Votre mot de passe a été réinitialisé avec succès.");
        
        return "redirect:/login?success";
    }
}