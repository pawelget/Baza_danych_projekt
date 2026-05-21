package com.example.bada.controller;

import com.example.bada.baza.Klienci;
import com.example.bada.baza.Placowki;
import com.example.bada.baza.Uzytkownik;
import com.example.bada.repozytoria.klient_repo;
import com.example.bada.repozytoria.placowki_repo;
import com.example.bada.repozytoria.uzytkownik_repo;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/uzytkownicy")
public class AdminUzytkownicyController {

    private final uzytkownik_repo uzytkownikRepo;
    private final klient_repo klientRepo;
    private final placowki_repo placowkiRepo;
    private final PasswordEncoder passwordEncoder;

    public AdminUzytkownicyController(uzytkownik_repo uzytkownikRepo,
                                      klient_repo klientRepo,
                                      placowki_repo placowkiRepo,
                                      PasswordEncoder passwordEncoder) {
        this.uzytkownikRepo = uzytkownikRepo;
        this.klientRepo = klientRepo;
        this.placowkiRepo = placowkiRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("uzytkownicy", uzytkownikRepo.findAll());
        return "admin-uzytkownicy";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Uzytkownik u = uzytkownikRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono użytkownika"));

        model.addAttribute("u", u);
        model.addAttribute("k", u.getKlient());
        model.addAttribute("placowki", placowkiRepo.findAll());

        return "admin-uzytkownik-edit";
    }

    @PostMapping("/{id}/edit")
    public String editSave(@PathVariable Long id,
                           @RequestParam String email,
                           @RequestParam String rola,

                           // reset hasła przez admina (opcjonalnie)
                           @RequestParam(required = false) String noweHaslo,
                           @RequestParam(required = false) String noweHaslo2,

                           // pola klienta (opcjonalne)
                           @RequestParam(required = false) String imie,
                           @RequestParam(required = false) String nazwisko,
                           @RequestParam(required = false) String numerTelefonu,
                           @RequestParam(required = false) Long placowkaId,

                           Model model) {

        Uzytkownik u = uzytkownikRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono użytkownika"));

        // --- walidacja email ---
        if (email == null || email.isBlank()) {
            model.addAttribute("u", u);
            model.addAttribute("k", u.getKlient());
            model.addAttribute("placowki", placowkiRepo.findAll());
            model.addAttribute("error", "Email nie może być pusty.");
            return "admin-uzytkownik-edit";
        }

        // unikalność email
        uzytkownikRepo.findByEmail(email).ifPresent(inny -> {
            if (!inny.getId().equals(u.getId())) {
                throw new RuntimeException("Email jest już zajęty.");
            }
        });

        boolean emailZmieniony = !email.equals(u.getEmail());

        u.setEmail(email);
        u.setRola(rola);

        // --- ZMIANA HASŁA (opcjonalna) ---
        boolean adminChceZmianeHasla = noweHaslo != null && !noweHaslo.isBlank();

        if (adminChceZmianeHasla) {
            if (noweHaslo.length() < 8) {
                model.addAttribute("u", u);
                model.addAttribute("k", u.getKlient());
                model.addAttribute("placowki", placowkiRepo.findAll());
                model.addAttribute("error", "Nowe hasło musi mieć min. 8 znaków.");
                return "admin-uzytkownik-edit";
            }
            if (noweHaslo2 == null || !noweHaslo.equals(noweHaslo2)) {
                model.addAttribute("u", u);
                model.addAttribute("k", u.getKlient());
                model.addAttribute("placowki", placowkiRepo.findAll());
                model.addAttribute("error", "Powtórzone hasło nie pasuje.");
                return "admin-uzytkownik-edit";
            }

            u.setHaslo(passwordEncoder.encode(noweHaslo));
        }

        // --- klient (jeśli istnieje) ---
        Klienci k = u.getKlient();
        if (k != null) {

            if (numerTelefonu != null && !numerTelefonu.matches("\\d{9}")) {
                model.addAttribute("u", u);
                model.addAttribute("k", k);
                model.addAttribute("placowki", placowkiRepo.findAll());
                model.addAttribute("error", "Numer telefonu musi mieć dokładnie 9 cyfr.");
                return "admin-uzytkownik-edit";
            }

            if (imie != null) k.setImie(imie);
            if (nazwisko != null) k.setNazwisko(nazwisko);
            if (numerTelefonu != null) k.setNumerTelefonu(numerTelefonu);

            if (emailZmieniony) {
                k.setEmail(email);
            }

            if (placowkaId != null) {
                Placowki p = placowkiRepo.findById(placowkaId)
                        .orElseThrow(() -> new RuntimeException("Nie znaleziono placówki"));
                k.setPlacowkiIdPlacowki(p);
            }

            klientRepo.save(k);
        }

        uzytkownikRepo.save(u);

        return "redirect:/admin/uzytkownicy";
    }

    @PostMapping("/{id}/delete")
    public String usun(@PathVariable Long id) {
        Uzytkownik u = uzytkownikRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono użytkownika"));

        u.setKlient(null);
        uzytkownikRepo.save(u);

        uzytkownikRepo.deleteById(id);
        return "redirect:/admin/uzytkownicy";
    }
}
