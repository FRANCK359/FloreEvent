package com.location.event.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LegalController {

    @GetMapping("/cgu")
    public String cgu() {
        return "cgu";
    }

    @GetMapping("/privacy")
    public String privacy() {
        return "privacy";
    }
}