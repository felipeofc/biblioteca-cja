package com.cja.biblioteca.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.security.core.Authentication;

@Controller
public class HomeController {

    // Página de login
    @GetMapping("/")
    public String login() {
        return "login";
    }

    // Dashboard
    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication authentication) {

        // Nome do usuário que está conectado
        model.addAttribute("usuarioLogado", authentication.getName());

        return "dashboard";
    }
}