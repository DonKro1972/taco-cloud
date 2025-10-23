package com.kenneth.taco.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Enkel controller for hjemmesiden.
 * Håndterer GET requests til root URL "/".
 */
@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "home";  // Returnerer home.html template
    }
}
