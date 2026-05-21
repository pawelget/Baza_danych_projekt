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
@RequestMapping("/klienci")
public class KlienciController {

    private final klient_repo klientRepo;
    private final placowki_repo placowkiRepo;
    private final uzytkownik_repo uzytkownikRepo;
    private final PasswordEncoder passwordEncoder;

    public KlienciController(klient_repo klientRepo, placowki_repo placowkiRepo,
                             uzytkownik_repo uzytkownikRepo,PasswordEncoder passwordEncoder) {
        this.klientRepo = klientRepo;
        this.placowkiRepo = placowkiRepo;
        this.uzytkownikRepo = uzytkownikRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/dodaj")
    public String pokazFormularz(Model model) {
        Long DEFAULT_PLACOWKA_ID = 1L; // <- ustaw swoje ID
        Placowki p = placowkiRepo.findById(DEFAULT_PLACOWKA_ID)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono placówki domyślnej"));

        model.addAttribute("placowkaId", p.getId());
        model.addAttribute("placowkaNazwa", p.getNazwa());

        return "dodaj-klienta";
    }

    @PostMapping("/dodaj")
    public String dodajKlienta(@RequestParam String imie,
                               @RequestParam String nazwisko,
                               @RequestParam String numerTelefonu,
                               @RequestParam(required = false) String email,
                               @RequestParam Long placowkaId,
                               Model model) {

        Long DEFAULT_PLACOWKA_ID = 1L; // <- ustaw swoje ID
        Placowki p = placowkiRepo.findById(DEFAULT_PLACOWKA_ID)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono placówki domyślnej"));

        // Email potrzebny do konta
        if (email == null || email.isBlank()) {
            model.addAttribute("placowki", placowkiRepo.findAll());
            model.addAttribute("error", "Email jest wymagany do utworzenia konta.");
            return "dodaj-klienta";
        }
        // Sprawdź czy konto już istnieje
        if (uzytkownikRepo.findByEmail(email).isPresent()) {
            model.addAttribute("placowki", placowkiRepo.findAll());
            model.addAttribute("error", "Użytkownik z takim emailem już istnieje.");
            return "dodaj-klienta";
        }

        Placowki placowka = placowkiRepo.findById(placowkaId)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono placówki"));

        Klienci klient = new Klienci();
        klient.setImie(imie);
        klient.setNazwisko(nazwisko);
        klient.setNumerTelefonu(numerTelefonu);
        klient.setEmail(email);
        klient.setPlacowkiIdPlacowki(placowka);

        Klienci zapisanyKlient = klientRepo.save(klient);

        String hasloTymczasowe = generujHaslo(10);
        // 3) zapis konta
        Uzytkownik u = new Uzytkownik();
        u.setEmail(email);
        u.setHaslo(passwordEncoder.encode(hasloTymczasowe));
        u.setRola("ROLE_KLIENT");
        u.setKlient(zapisanyKlient);

        uzytkownikRepo.save(u);

        model.addAttribute("sukces", "Klient został dodany i utworzono konto do logowania.");
        model.addAttribute("tempHaslo", hasloTymczasowe);
        model.addAttribute("placowki", placowkiRepo.findAll());
        return "dodaj-klienta";

    }

    private String generujHaslo(int dlugosc) {
        String znaki = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789!@#$%";
        StringBuilder sb = new StringBuilder(dlugosc);
        java.security.SecureRandom rnd = new java.security.SecureRandom();
        for (int i = 0; i < dlugosc; i++) {
            sb.append(znaki.charAt(rnd.nextInt(znaki.length())));
        }
        return sb.toString();
    }
}