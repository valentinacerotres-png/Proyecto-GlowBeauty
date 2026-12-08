
package com.example.demo.controller;

import com.example.demo.model.Producto;
import com.example.demo.repository.ProductoRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class CarritoController {

    private final ProductoRepository productoRepository;

    public CarritoController(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    @PostMapping("/carrito/agregar/{id}")
    public String agregarProducto(
            @PathVariable Integer id,
            HttpSession session) {

        Producto producto = productoRepository.findById(id).orElse(null);

        if (producto != null) {
            Map<Integer, Integer> carrito =
                    (Map<Integer, Integer>) session.getAttribute("carrito");

            if (carrito == null) {
                carrito = new HashMap<>();
            }

            carrito.put(id, carrito.getOrDefault(id, 0) + 1);

            session.setAttribute("carrito", carrito);
        }

        return "redirect:/productos";
    }

    @GetMapping("/carrito")
    public String verCarrito(HttpSession session, Model model) {

        Map<Integer, Integer> carrito =
                (Map<Integer, Integer>) session.getAttribute("carrito");

        List<Map<String, Object>> items = new ArrayList<>();
        double total = 0;

        if (carrito != null) {
            for (Map.Entry<Integer, Integer> entrada : carrito.entrySet()) {

                Producto producto = productoRepository
                        .findById(entrada.getKey()).orElse(null);

                if (producto != null) {
                    int cantidad = entrada.getValue();
                    double subtotal = producto.getPrecio() * cantidad;

                    Map<String, Object> item = new HashMap<>();
                    item.put("producto", producto);
                    item.put("cantidad", cantidad);
                    item.put("subtotal", subtotal);

                    items.add(item);
                    total += subtotal;
                }
            }
        }

        model.addAttribute("items", items);
        model.addAttribute("total", total);

        return "carrito";
    }

    @PostMapping("/carrito/eliminar/{id}")
    public String eliminarProducto(
            @PathVariable Integer id,
            HttpSession session) {

        Map<Integer, Integer> carrito =
                (Map<Integer, Integer>) session.getAttribute("carrito");

        if (carrito != null) {
            carrito.remove(id);
        }

        return "redirect:/carrito";
    }


    @PostMapping("/carrito/comprar")
    @Transactional
    public String finalizarCompra(
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Map<Integer, Integer> carrito =
                (Map<Integer, Integer>) session.getAttribute("carrito");

        if (carrito == null || carrito.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "errorCompra", "Tu carrito está vacío.");
            return "redirect:/carrito";
        }

        // Primero verificamos que haya suficiente inventario.
        for (Map.Entry<Integer, Integer> entrada : carrito.entrySet()) {

            Producto producto = productoRepository
                    .findById(entrada.getKey()).orElse(null);

            if (producto == null ||
                    producto.getStock() == null ||
                    producto.getStock() < entrada.getValue()) {

                redirectAttributes.addFlashAttribute(
                        "errorCompra",
                        "No hay suficiente inventario para completar tu compra.");

                return "redirect:/carrito";
            }
        }

        // Si todos los productos tienen stock, descontamos las unidades.
        for (Map.Entry<Integer, Integer> entrada : carrito.entrySet()) {

            Producto producto = productoRepository
                    .findById(entrada.getKey()).orElseThrow();

            producto.setStock(
                    producto.getStock() - entrada.getValue());

            productoRepository.save(producto);
        }

        session.removeAttribute("carrito");

        redirectAttributes.addFlashAttribute(
                "mensajeCompra",
                "¡Compra realizada exitosamente! Gracias por elegir GLOW BEAUTY.");

        return "redirect:/carrito";
    }

}

