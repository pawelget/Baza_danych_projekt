package com.example.bada.controller;

import com.example.bada.baza.Klienci;
import com.example.bada.baza.Uzytkownik;
import com.example.bada.repozytoria.klient_repo;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import com.example.bada.repozytoria.uzytkownik_repo;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
public class EdycjaDanychController {

    private final uzytkownik_repo uzytkownikRepository;
    private final klient_repo klientRepository;

    public EdycjaDanychController(uzytkownik_repo uzytkownikRepository,
                                  klient_repo klientRepository) {
        this.uzytkownikRepository = uzytkownikRepository;
        this.klientRepository = klientRepository;
    }

    // ===== GET =====
    @GetMapping("/edycja-danych")
    public String edycjaDanych(Model model, Authentication auth) {

        String email = auth.getName();

        Uzytkownik uzytkownik = uzytkownikRepository
                .findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Brak użytkownika"));

        Klienci klient = uzytkownik.getKlient();

        model.addAttribute("email", uzytkownik.getEmail());
        model.addAttribute("klient", klient);

        return "edycja-danych";
    }


    // ===== POST =====
    @PostMapping("/edycja-danych")
    public String zapiszDane(
            @RequestParam String imie,
            @RequestParam String nazwisko,
            @RequestParam String numerTelefonu,
            Principal principal,
            RedirectAttributes redirectAttributes  // DODANE
    ) {
        String email = principal.getName();

        Uzytkownik uzytkownik = uzytkownikRepository
                .findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Brak użytkownika"));

        Klienci klient = uzytkownik.getKlient();

        klient.setImie(imie);
        klient.setNazwisko(nazwisko);
        klient.setNumerTelefonu(numerTelefonu);

        klientRepository.save(klient);

        // DODANE - komunikat sukcesu
        redirectAttributes.addFlashAttribute("success", "Dane zostały zaktualizowane!");

        return "redirect:/mojeDane";
    }

}
