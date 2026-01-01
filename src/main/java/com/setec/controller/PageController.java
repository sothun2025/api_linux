package com.setec.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.setec.repos.ProductRepo;

@Controller
public class PageController {

    private final ProductRepo productRepo;

    public PageController(ProductRepo productRepo) {
        this.productRepo = productRepo;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("products", productRepo.findAll());
        return "index"; // index.html
    }
}
