package com.location.event.controller;

import com.location.event.entity.ContactMessage;
import com.location.event.repository.ContactMessageRepository;
import com.location.event.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/contact")
@RequiredArgsConstructor
public class ContactController {

    private final ContactMessageRepository contactMessageRepository;
    private final EmailService emailService;

    @GetMapping
    public String contactForm(Model model) {
        model.addAttribute("message", new ContactMessage());
        return "contact";
    }

    @PostMapping
    public String sendMessage(@ModelAttribute ContactMessage message, Model model) {
        contactMessageRepository.save(message);
        
        emailService.sendSimpleEmail(
            "tatchoum.nadine@hotmail.com",
            "Nouveau message de " + message.getName(),
            "Nom: " + message.getName() + "\nEmail: " + message.getEmail() + 
            "\nTéléphone: " + (message.getPhone() != null ? message.getPhone() : "Non donné") +
            "\nVille: " + (message.getCity() != null ? message.getCity() : "Non donnée") +
            "\n\nMessage:\n" + message.getContent()
        );
        
        model.addAttribute("success", true);
        model.addAttribute("message", new ContactMessage());
        return "contact";
    }
}