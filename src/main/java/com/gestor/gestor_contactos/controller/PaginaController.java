package com.gestor.gestor_contactos.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PaginaController {

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/")
    public String inicio(@AuthenticationPrincipal UserDetails usuario, Model model) {
        model.addAttribute("username", usuario.getUsername());
        return "inicio";
    }
}
