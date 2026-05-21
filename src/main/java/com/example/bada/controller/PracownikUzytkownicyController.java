package com.example.bada.controller;

import com.example.bada.repozytoria.uzytkownik_repo;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/pracownik/uzytkownicy")
public class PracownikUzytkownicyController {

    private final uzytkownik_repo uzytkownikRepo;

    public PracownikUzytkownicyController(uzytkownik_repo uzytkownikRepo) {
        this.uzytkownikRepo = uzytkownikRepo;
    }

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("uzytkownicy", uzytkownikRepo.findAll());
        return "pracownik-uzytkownicy";
    }
}
