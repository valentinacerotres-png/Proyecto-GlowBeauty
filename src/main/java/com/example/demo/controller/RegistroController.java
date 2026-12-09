package com.example.demo.controller;

import com.example.demo.model.Usuario;
import com.example.demo.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RegistroController {

    private final UsuarioService usuarioService;

    public RegistroController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/registro")
    public String mostrarRegistro() {
        return "registro";
    }

    @PostMapping("/registro")
    public String registrarUsuario(
            @RequestParam String nombre,
            @RequestParam String apellidos,
            @RequestParam String correo,
            @RequestParam String contrasena,
            Model model) {

        try {
            Usuario usuario = new Usuario();

            usuario.setNombre(nombre);
            usuario.setApellidos(apellidos);
            usuario.setCorreo(correo);
            usuario.setContrasena(contrasena);
            usuario.setRol(Usuario.Rol.CLIENTE);

            usuarioService.registrar(usuario);

            System.out.println("USUARIO REGISTRADO: " + usuario.getCorreo());

            return "redirect:/login?registroExitoso";

        } catch (RuntimeException e) {

            model.addAttribute("error", e.getMessage());

            return "registro";
        }
    }
}