package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginWebController {

    @GetMapping("/login")
    public String mostrarLogin(
            @RequestParam(required = false) String registroExitoso,
            @RequestParam(required = false) String error,
            Model model) {

        if (registroExitoso != null) {
            model.addAttribute(
                    "mensaje",
                    "¡Registro exitoso! Ahora puedes iniciar sesión."
            );
        }

        if (error != null) {
            model.addAttribute(
                    "error",
                    "Correo o contraseña incorrectos."
            );
        }

        return "login";
    }
}


