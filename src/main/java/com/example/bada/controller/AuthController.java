package com.example.bada.controller;

import com.example.bada.baza.Klienci;
import com.example.bada.baza.Placowki;
import com.example.bada.baza.Uzytkownik;
import com.example.bada.repozytoria.klient_repo;
import com.example.bada.repozytoria.placowki_repo;
import com.example.bada.repozytoria.uzytkownik_repo;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final klient_repo klientRepo;
    private final placowki_repo placowkiRepo;
    private final uzytkownik_repo uzytkownikRepo;
    private final PasswordEncoder passwordEncoder;

    public AuthController(klient_repo klientRepo,
                          placowki_repo placowkiRepo,
                          uzytkownik_repo uzytkownikRepo,
                          PasswordEncoder passwordEncoder) {
        this.klientRepo = klientRepo;
        this.placowkiRepo = placowkiRepo;
        this.uzytkownikRepo = uzytkownikRepo;
        this.passwordEncoder = passwordEncoder;
    }

    // ---------- REJESTRACJA ----------

    @GetMapping("/rejestracja")
    public String pokazFormularzRejestracji(Model model) {
        Long DEFAULT_PLACOWKA_ID = 1L;
        Placowki p = placowkiRepo.findById(DEFAULT_PLACOWKA_ID)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono placówki domyślnej"));

        model.addAttribute("placowkaId", p.getId());
        model.addAttribute("placowkaNazwa", p.getNazwa());
        return "rejestracja";
    }

    @PostMapping("/rejestracja")
    public String zarejestruj(
            @RequestParam String imie,
            @RequestParam String nazwisko,
            @RequestParam String numerTelefonu,
            @RequestParam String email,
            @RequestParam String haslo,
            @RequestParam String haslo2,
            @RequestParam(required = false) Long placowkaId,
            Model model) {

        Long DEFAULT_PLACOWKA_ID = 1L;
        Placowki placowka = placowkiRepo.findById(DEFAULT_PLACOWKA_ID)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono placówki domyślnej"));

        // --- WALIDACJA NUMERU TELEFONU ---
        if (!numerTelefonu.matches("\\d{9}")) {
            model.addAttribute("placowki", placowkiRepo.findAll());
            model.addAttribute("error", "Numer telefonu musi mieć dokładnie 9 cyfr.");
            return "rejestracja";
        }

        // --- WALIDACJA POWTÓRZONEGO HASŁA ---
        if (haslo2 == null || !haslo.equals(haslo2)) {
            model.addAttribute("error", "Hasła nie są identyczne.");
            return "rejestracja";
        }

        // --- WALIDACJA HASŁA ---
        if (!haslo.matches("^(?=.*[A-Z])(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]).{8,30}$")) {
            model.addAttribute("placowki", placowkiRepo.findAll());
            model.addAttribute("error", "Hasło musi mieć 8-30 znaków, zawierać co najmniej jedną dużą literę i jeden znak specjalny.");
            return "rejestracja";
        }

        // --- WALIDACJA CZY EMAIL JUŻ ISTNIEJE ---
        if (uzytkownikRepo.findByEmail(email).isPresent()) {
            return "redirect:/rejestracja?error=email";
        }

        if (!imie.matches("^[A-Za-zĄąĆćĘęŁłŃńÓóŚśŻżŹź\\- ]+$")) {
            model.addAttribute("error", "Imię może zawierać tylko litery.");
            return "rejestracja";
        }

        if (!nazwisko.matches("^[A-Za-zĄąĆćĘęŁłŃńÓóŚśŻżŹź\\- ]+$")) {
            model.addAttribute("error", "Nazwisko może zawierać tylko litery.");
            return "rejestracja";
        }

        Klienci klient = new Klienci();
        klient.setImie(imie);
        klient.setNazwisko(nazwisko);
        klient.setNumerTelefonu(numerTelefonu);
        klient.setEmail(email);
        klient.setPlacowkiIdPlacowki(placowka);

        Klienci zapisanyKlient = klientRepo.save(klient);

        Uzytkownik u = new Uzytkownik();
        u.setEmail(email);
        u.setHaslo(passwordEncoder.encode(haslo));
        u.setRola("ROLE_KLIENT");
        u.setKlient(zapisanyKlient);

        uzytkownikRepo.save(u);

        model.addAttribute("msg", "Konto zostało utworzone. Teraz możesz się zalogować.");
        return "rejestracja-success";
    }

    // ---------- LOGOWANIE (formularz) ----------

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    // ---------- LOGOWANIE UDANE ----------

    @GetMapping("/login/success")
    public String loginSuccess(Authentication authentication, Model model) {

        String email = authentication.getName(); // email zalogowanego użytkownika

        Uzytkownik user = uzytkownikRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono użytkownika"));

        String imie;

        if (user.getKlient() != null) {
            imie = user.getKlient().getImie();
        }
        // jeśli to admin (brak klienta, logowanie po emailu)
        else {
            imie = email; // np. admin@dk.pl

        }

        model.addAttribute("imie", imie);

        return "login-success";
    }

    // ---------- LOGOWANIE NIEUDANE ----------

    @GetMapping("/login/fail")
    public String loginFail() {
        return "login-fail";
    }

}
