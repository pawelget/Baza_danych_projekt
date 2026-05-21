package com.example.bada.controller;

import com.example.bada.baza.Klienci;
import com.example.bada.repozytoria.klient_repo;
import com.example.bada.repozytoria.uzytkownik_repo;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;

@Controller
@RequestMapping("/pracownik/klienci")
public class PracownikKlienciController {

    private final klient_repo klientRepo;
    private final uzytkownik_repo uzytkownikRepo;

    public PracownikKlienciController(klient_repo klientRepo, uzytkownik_repo uzytkownikRepo) {
        this.klientRepo = klientRepo;
        this.uzytkownikRepo = uzytkownikRepo;
    }

    @GetMapping
    public String lista(Model model) {
        var klienci = klientRepo.findAll();

        var maKonto = new HashMap<Long, Boolean>();
        var uzytkownicy = uzytkownikRepo.findAll();

        for (Klienci k : klienci) {
            boolean exists = uzytkownicy.stream()
                    .anyMatch(u -> u.getKlient() != null && u.getKlient().getId().equals(k.getId()));
            maKonto.put(k.getId(), exists);
        }

        model.addAttribute("klienci", klienci);
        model.addAttribute("maKonto", maKonto);
        return "pracownik-klienci";
    }
}
