

package com.example.demo.controller;

import com.example.demo.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginWebController {

    private final UsuarioService usuarioService;

    public LoginWebController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/login")
    public String mostrarLogin(
            @RequestParam(required = false) String registroExitoso,
            Model model) {

        if (registroExitoso != null) {
            model.addAttribute("mensaje",
                    "¡Tu registro fue exitoso! Ahora puedes iniciar sesión.");
        }

        return "login";
    }

    @PostMapping("/login")
    public String iniciarSesion(
            @RequestParam String correo,
            @RequestParam String contrasena,
            Model model) {

        if (usuarioService.iniciarSesion(correo, contrasena).isPresent()) {
            return "redirect:/productos";
        }

        model.addAttribute("error",
                "Correo o contraseña incorrectos.");

        return "login";
    }
}


