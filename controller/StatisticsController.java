package com.example.springmvclab.controller;

// Tambahkan import di bawah ini agar error "cannot find symbol" hilang
import com.example.springmvclab.model.Product;
import com.example.springmvclab.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class StatisticsController {
    private final ProductService productService;

    // Constructor Injection
    public StatisticsController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/statistics")
    public String showStatistics(Model model) {
        List<Product> products = productService.findAll();

        // 1. Total semua produk
        model.addAttribute("totalProducts", products.size());

        // 2. Total produk per kategori (Map<String, Long>)
        Map<String, Long> categoryStats = products.stream()
                .collect(Collectors.groupingBy(Product::getCategory, Collectors.counting()));
        model.addAttribute("categoryStats", categoryStats);

        // 3. Produk Termahal & Termurah
        Product expensive = products.stream().max(Comparator.comparing(Product::getPrice)).orElse(null);
        Product cheapest = products.stream().min(Comparator.comparing(Product::getPrice)).orElse(null);
        model.addAttribute("expensive", expensive);
        model.addAttribute("cheapest", cheapest);

        // 4. Rata-rata harga
        double avg = products.stream().mapToDouble(Product::getPrice).average().orElse(0.0);
        model.addAttribute("avgPrice", avg);

        // 5. Jumlah stok < 20
        long lowStock = products.stream().filter(p -> p.getStock() < 20).count();
        model.addAttribute("lowStockCount", lowStock);

        model.addAttribute("categoryStats", productService.getCountByCategory());

        return "statistics";
    }
}