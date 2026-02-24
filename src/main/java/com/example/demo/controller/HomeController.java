package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    /**
     * Root "/" → redirect to Swagger UI để tránh 404 khi mở http://localhost:8080/
     */
    @GetMapping("/")
    public String home() {
        return "redirect:/swagger-ui.html";
    }
}
