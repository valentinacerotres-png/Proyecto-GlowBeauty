package com.example.demo.controller;

import com.example.demo.repository.ProductoRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ProductoWebController {

    private final ProductoRepository productoRepository;

    public ProductoWebController(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    @GetMapping("/productos")
    public String mostrarProductos(Model model) {

        model.addAttribute("productos", productoRepository.findAll());

        return "productos";
    }
}