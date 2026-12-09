package com.demo.controller.api;

import com.demo.entity.Product;
import com.demo.repository.ProductRepository;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ApiProductController {
    private final ProductRepository productRepository;
    public ApiProductController(ProductRepository productRepository){ this.productRepository = productRepository; }

    @GetMapping
    // 功能：執行「list」這個步驟並回傳處理結果。
    public List<Product> list(@RequestParam(required = false) String category){
        return category == null || category.isBlank()
                ? productRepository.findAll()
                : productRepository.findByCategoryOrderByIdAsc(category);
    }

    @GetMapping("/{id}")
    // 功能：執行「detail」這個步驟並回傳處理結果。
    public Product detail(@PathVariable Long id){
        return productRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("找不到商品"));
    }
}
