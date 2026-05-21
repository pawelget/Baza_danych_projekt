package com.example.bada.controller;

import com.example.bada.baza.Klienci;
import com.example.bada.baza.Uzytkownik;
import com.example.bada.repozytoria.klient_repo;
import com.example.bada.repozytoria.uzytkownik_repo;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class KontoController {

    private final uzytkownik_repo uzytkownikRepo;
    private final klient_repo klientRepo;
    private final PasswordEncoder passwordEncoder;

    public KontoController(uzytkownik_repo uzytkownikRepo,
                           klient_repo klientRepo,
                           PasswordEncoder passwordEncoder) {
        this.uzytkownikRepo = uzytkownikRepo;
        this.klientRepo = klientRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/konto")
    public String konto(Authentication auth, Model model) {
        Uzytkownik u = uzytkownikRepo.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("Nie znaleziono użytkownika"));

        model.addAttribute("email", u.getEmail());
        return "konto";
    }

    @Transactional
    @PostMapping("/konto")
    public String zapisz(Authentication auth,
                         @RequestParam String email,
                         @RequestParam String stareHaslo,
                         @RequestParam(required = false) String noweHaslo,
                         @RequestParam(required = false) String noweHaslo2,
                         Model model,
                         HttpServletRequest request,
                         HttpServletResponse response) {

        Uzytkownik u = uzytkownikRepo.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("Nie znaleziono użytkownika"));

        // 1) Sprawdź stare hasło
        if (!passwordEncoder.matches(stareHaslo, u.getHaslo())) {
            model.addAttribute("email", u.getEmail());
            model.addAttribute("error", "Nieprawidłowe stare hasło.");
            return "konto";
        }

        // 2) Walidacja email
        if (email == null || email.isBlank()) {
            model.addAttribute("email", u.getEmail());
            model.addAttribute("error", "Email nie może być pusty.");
            return "konto";
        }

        boolean emailZmieniony = !email.equals(u.getEmail());

        // 3) Jeżeli email się zmienia — sprawdź, czy nie jest zajęty (w tabeli uzytkownik)
        if (emailZmieniony && uzytkownikRepo.findByEmail(email).isPresent()) {
            model.addAttribute("email", u.getEmail());
            model.addAttribute("error", "Ten email jest już zajęty.");
            return "konto";
        }

        // 4) Zmiana hasła (opcjonalna)
        boolean chceZmienicHaslo = (noweHaslo != null && !noweHaslo.isBlank());
        if (chceZmienicHaslo) {
            if (noweHaslo2 == null || !noweHaslo.equals(noweHaslo2)) {
                model.addAttribute("email", u.getEmail());
                model.addAttribute("error", "Nowe hasła nie są identyczne.");
                return "konto";
            }
            if (noweHaslo.length() < 8) {
                model.addAttribute("email", u.getEmail());
                model.addAttribute("error", "Nowe hasło musi mieć minimum 8 znaków, dużą literę i znak specjalny.");
                return "konto";
            }
            u.setHaslo(passwordEncoder.encode(noweHaslo));
        }

        // 5) Zapisz email w obu encjach
        if (emailZmieniony) {
            u.setEmail(email);

            Klienci k = u.getKlient();
            if (k != null) {
                k.setEmail(email);
                klientRepo.save(k); // pewny zapis, niezależny od kaskad
            }
        }

        uzytkownikRepo.save(u);

        // 6) Po zmianie emaila wyloguj i każ zalogować się ponownie
        if (emailZmieniony) {
            new SecurityContextLogoutHandler().logout(request, response, auth);
            return "redirect:/login?emailChanged";
        }

        model.addAttribute("email", u.getEmail());
        model.addAttribute("success", "Zapisano zmiany.");
        return "konto";
    }
}
