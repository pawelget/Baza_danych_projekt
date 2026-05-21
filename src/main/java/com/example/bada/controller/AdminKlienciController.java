    package com.example.bada.controller;

    import com.example.bada.baza.Klienci;
    import com.example.bada.baza.Placowki;
    import com.example.bada.baza.Uzytkownik;
    import com.example.bada.repozytoria.klient_repo;
    import com.example.bada.repozytoria.placowki_repo;
    import com.example.bada.repozytoria.uzytkownik_repo;
    import org.springframework.stereotype.Controller;
    import org.springframework.ui.Model;
    import org.springframework.web.bind.annotation.*;
    import org.springframework.dao.DataIntegrityViolationException;
    import org.springframework.transaction.annotation.Transactional;


    @Controller
    @RequestMapping("/admin/klienci")
    public class AdminKlienciController {

        private final klient_repo klientRepo;
        private final placowki_repo placowkiRepo;
        private final uzytkownik_repo uzytkownikRepo;

        public AdminKlienciController(klient_repo klientRepo,
                                      placowki_repo placowkiRepo,
                                      uzytkownik_repo uzytkownikRepo) {
            this.klientRepo = klientRepo;
            this.placowkiRepo = placowkiRepo;
            this.uzytkownikRepo = uzytkownikRepo;
        }

        // LISTA KLIENTÓW + informacja "ma konto"

        @GetMapping
        public String lista(Model model) {
            var klienci = klientRepo.findAll();

            var maKonto = new java.util.HashMap<Long, Boolean>();
            var uzytkownicy = uzytkownikRepo.findAll();
            for (Klienci k : klienci) {
                boolean exists = uzytkownicy.stream()
                        .anyMatch(u -> u.getKlient() != null && u.getKlient().getId().equals(k.getId()));
                maKonto.put(k.getId(), exists);
            }

            model.addAttribute("klienci", klienci);
            model.addAttribute("maKonto", maKonto);
            return "admin-klienci";
        }

        // FORMULARZ EDYCJI KLIENTA
        @GetMapping("/{id}/edit")
        public String editForm(@PathVariable Long id, Model model) {
            Klienci k = klientRepo.findById(id)
                    .orElseThrow(() -> new RuntimeException("Nie znaleziono klienta"));

            // czy ma konto?
            boolean maKonto = uzytkownikRepo.findAll().stream()
                    .anyMatch(u -> u.getKlient() != null && u.getKlient().getId().equals(k.getId()));

            model.addAttribute("k", k);
            model.addAttribute("placowki", placowkiRepo.findAll());
            model.addAttribute("maKonto", maKonto);

            return "admin-klient-edit";
        }

        // ZAPIS EDYCJI KLIENTA + synchro email -> Uzytkownik
        @PostMapping("/{id}/edit")
        public String editSave(@PathVariable Long id,
                               @RequestParam String imie,
                               @RequestParam String nazwisko,
                               @RequestParam String numerTelefonu,
                               @RequestParam(required = false) String email,
                               @RequestParam Long placowkaId,
                               Model model) {

            Klienci k = klientRepo.findById(id)
                    .orElseThrow(() -> new RuntimeException("Nie znaleziono klienta"));

            // walidacja telefonu (jak u Ciebie)
            if (!numerTelefonu.matches("\\d{9}")) {
                model.addAttribute("k", k);
                model.addAttribute("placowki", placowkiRepo.findAll());
                model.addAttribute("error", "Numer telefonu musi mieć dokładnie 9 cyfr.");
                return "admin-klient-edit";
            }

            String staryEmail = k.getEmail();
            boolean emailZmieniony =
                    (staryEmail == null && email != null && !email.isBlank()) ||
                            (staryEmail != null && email != null && !staryEmail.equals(email)) ||
                            (staryEmail != null && (email == null || email.isBlank())); // np. wyczyszczenie

            k.setImie(imie);
            k.setNazwisko(nazwisko);
            k.setNumerTelefonu(numerTelefonu);
            k.setEmail(email);

            Placowki p = placowkiRepo.findById(placowkaId)
                    .orElseThrow(() -> new RuntimeException("Nie znaleziono placówki"));
            k.setPlacowkiIdPlacowki(p);

            klientRepo.save(k);

            // SYNCHRO: jeśli klient ma konto (Uzytkownik wskazuje na tego klienta), to ustaw email także w Uzytkownik
            if (emailZmieniony) {
                Uzytkownik u = uzytkownikRepo.findAll().stream()
                        .filter(x -> x.getKlient() != null && x.getKlient().getId().equals(k.getId()))
                        .findFirst()
                        .orElse(null);

                if (u != null) {
                    // unikalność email w UZYTKOWNICY
                    if (email == null || email.isBlank()) {
                        model.addAttribute("k", k);
                        model.addAttribute("placowki", placowkiRepo.findAll());
                        model.addAttribute("error", "Nie można wyczyścić emaila klienta, jeśli ma konto do logowania.");
                        return "admin-klient-edit";
                    }

                    uzytkownikRepo.findByEmail(email).ifPresent(inny -> {
                        if (!inny.getId().equals(u.getId())) {
                            throw new RuntimeException("Email jest już zajęty (w tabeli UZYTKOWNICY).");
                        }
                    });

                    u.setEmail(email);
                    uzytkownikRepo.save(u);
                }
            }

            return "redirect:/admin/klienci";
        }

        @Transactional
        @PostMapping("/{id}/delete")
        public String usun(@PathVariable Long id, Model model) {
            try {
                // 1) jeśli klient ma konto -> usuń konto (żeby FK nie blokowało)
                uzytkownikRepo.findByKlient_Id(id).ifPresent(u -> {
                    u.setKlient(null);        // odpinamy FK
                    uzytkownikRepo.save(u);
                    uzytkownikRepo.delete(u); // usuwamy konto
                });

                // 2) usuń klienta
                klientRepo.deleteById(id);

                return "redirect:/admin/klienci";

            } catch (DataIntegrityViolationException e) {
                // 3) jeśli klient ma inne powiązania w bazie (np. uczestnictwa), nie da się go usunąć
                model.addAttribute("klienci", klientRepo.findAll());

                var maKonto = new java.util.HashMap<Long, Boolean>();
                for (Klienci k : klientRepo.findAll()) {
                    maKonto.put(k.getId(), uzytkownikRepo.findByKlient_Id(k.getId()).isPresent());
                }
                model.addAttribute("maKonto", maKonto);

                model.addAttribute("error",
                        "Nie można usunąć klienta, bo istnieją powiązania w bazie (np. uczestnictwa / rezerwacje). " +
                                "Najpierw usuń powiązane rekordy.");
                return "admin-klienci";
            }
        }
    }
