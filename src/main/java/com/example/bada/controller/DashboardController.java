package com.example.bada.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    /*
    DashboardController → DECYDUJE gdzie użytkownik ma trafić po zalogowaniu, sprawdza jaką rolę ma użytkownik i przekierowuje go w odpowiednie miejsce.
    PerspectivePagesController → WYŚWIETLA konkretne strony (admin / user), zwraca widoki HTML
     */
    @GetMapping("/main")
    public String defaultAfterLogin(HttpServletRequest request) {
        if (request.isUserInRole("ADMIN")) {
            return "redirect:/main_admin";
        } else if (request.isUserInRole("PRACOWNIK")) {
            return "redirect:/main_pracownik";
        }
        else if (request.isUserInRole("KLIENT")) {
            return "redirect:/main_user";
        }
        return "redirect:/";
    }
}
