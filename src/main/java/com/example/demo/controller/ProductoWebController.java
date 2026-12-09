
package com.example.demo.controller;

import com.example.demo.repository.ProductoRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ProductoWebController {

    private final ProductoRepository productoRepository;

    public ProductoWebController(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    @GetMapping("/productos")
    public String mostrarProductos(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String categoria,
            Model model) {

        if (nombre != null && !nombre.isBlank()) {
            model.addAttribute("productos",
                    productoRepository.findByNombreContainingIgnoreCase(nombre));

        } else if (categoria != null && !categoria.isBlank()) {
            model.addAttribute("productos",
                    productoRepository.findByCategoriaIgnoreCase(categoria));

        } else {
            model.addAttribute("productos", productoRepository.findAll());
            System.out.println("PRODUCTOS ENCONTRADOS: " + productoRepository.findAll().size());
        }

        model.addAttribute("nombreBuscado", nombre);
        model.addAttribute("categoriaSeleccionada", categoria);

        return "productos";
    }
}
