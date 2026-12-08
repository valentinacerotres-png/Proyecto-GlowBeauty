package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class RegistroWebController {

    @GetMapping("/registro")
    public String mostrarRegistro() {
        return "registro";
    }
}
