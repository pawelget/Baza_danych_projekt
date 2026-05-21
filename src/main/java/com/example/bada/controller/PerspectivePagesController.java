package com.example.bada.controller;

import com.example.bada.Service.KlienciService;
import com.example.bada.baza.Klienci;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

@Controller
public class PerspectivePagesController {

    @Autowired
    private KlienciService klienciService;

    @GetMapping("/main_admin")
    public String mainAdmin() {
        return "main_admin";
    }

    @GetMapping("/main_user")
    public String mainUser(Model model, Principal principal) {
        if (principal != null) {
            String email = principal.getName();
            Klienci klient = klienciService.findByEmail(email);
            model.addAttribute("klient", klient);
        }
        return "main_user";
    }

    @GetMapping("/main_pracownik")
    public String mainPracownik() {
        return "main_pracownik";
    }
}