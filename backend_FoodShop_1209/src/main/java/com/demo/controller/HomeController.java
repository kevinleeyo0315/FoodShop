package com.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.demo.repository.ProductRepository;

@Controller
public class HomeController {
    private final ProductRepository productRepository;

    public HomeController(ProductRepository productRepository){
        this.productRepository=productRepository;
    }

    @GetMapping("/")
    // 功能：執行「home」這個步驟並回傳處理結果。
    public String home(@RequestParam(required=false) String category, Model model){
        boolean all = category == null || category.isBlank();
        model.addAttribute("products", all
                ? productRepository.findAll()
                : productRepository.findByCategoryOrderByIdAsc(category));
        model.addAttribute("selectedCategory", all ? null : category);
        return "index";
    }
}
