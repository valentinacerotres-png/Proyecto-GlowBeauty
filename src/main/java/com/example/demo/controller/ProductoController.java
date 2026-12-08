package com.example.demo.controller;

import com.example.demo.model.Producto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    @PersistenceContext
    private EntityManager entityManager;

    @Transactional
    @PostMapping
    public ResponseEntity<Producto> create(@RequestBody Producto producto) {
        entityManager.persist(producto);
        return ResponseEntity.status(HttpStatus.CREATED).body(producto);
    }

    @GetMapping
    public List<Producto> getAll() {
        return entityManager.createQuery(
                "SELECT p FROM Producto p", Producto.class
        ).getResultList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Producto> getById(@PathVariable Integer id) {
        Producto producto = entityManager.find(Producto.class, id);

        return producto != null
                ? ResponseEntity.ok(producto)
                : ResponseEntity.notFound().build();
    }

    @Transactional
    @PutMapping("/{id}")
    public ResponseEntity<Producto> update(
            @PathVariable Integer id,
            @RequestBody Producto producto) {

        Producto existente = entityManager.find(Producto.class, id);

        if (existente == null) {
            return ResponseEntity.notFound().build();
        }

        existente.setNombre(producto.getNombre());
        existente.setPrecio(producto.getPrecio());
        existente.setCategoria(producto.getCategoria());
        existente.setUrlImagen(producto.getUrlImagen());

        entityManager.merge(existente);

        return ResponseEntity.ok(existente);
    }

    @Transactional
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {

        Producto producto = entityManager.find(Producto.class, id);

        if (producto == null) {
            return ResponseEntity.notFound().build();
        }

        entityManager.remove(producto);

        return ResponseEntity.noContent().build();
    }
}