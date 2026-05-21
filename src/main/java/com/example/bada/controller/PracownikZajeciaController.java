package com.example.bada.controller;

import com.example.bada.baza.*;
import com.example.bada.repozytoria.*;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.List;


@Controller
@RequestMapping("/pracownik/zajecia")
public class PracownikZajeciaController {

    private static final Long DEFAULT_PLACOWKA_ID = 1L;

    @Autowired private zajecia_repo zajeciaRepo;
    @Autowired private placowki_repo placowkiRepo;
    @Autowired private organizacja_zajec_repo organizacjaRepo;
    @Autowired private pracownicy_repo pracownicyRepo;
    @Autowired private uczestnictwo_w_zajeciach_repo uczestnictwoRepo;
    @Autowired private sale_repo saleRepo;
    @Autowired private sale_zajeciowe_repo saleZajecioweRepo;

    // Lista wszystkich zajęć
    @GetMapping
    public String listaZajec(Model model) {
        List<Zajecia> zajecia = zajeciaRepo.findAllOrderByData();

        // Załaduj wszystkie powiązane obiekty (eager loading)
        for (Zajecia z : zajecia) {
            if (z.getPlacowkiIdPlacowki() != null) {
                z.getPlacowkiIdPlacowki().getNazwa(); // force load
            }
            if (z.getOrganizacjaZajec() != null && !z.getOrganizacjaZajec().isEmpty()) {
                OrganizacjaZajec org = z.getOrganizacjaZajec().get(0);
                if (org.getPracownicyIdPracownika() != null) {
                    org.getPracownicyIdPracownika().getImie(); // force load
                    org.getPracownicyIdPracownika().getNazwisko(); // force load
                }
            }
        }

        model.addAttribute("zajecia", zajecia);
        return "pracownik-zajecia";
    }

    // Formularz dodawania nowych zajęć
    @GetMapping("/dodaj")
    public String dodajZajeciaForm(Model model) {

        // Pobierz zalogowanego pracownika
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName(); // lub jak identyfikujesz pracownika

        Pracownicy zalogowanyPracownik = pracownicyRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono pracownika"));

        // Pobierz domyślną placówkę
        Placowki domyslnaPlacowka = placowkiRepo.findById(DEFAULT_PLACOWKA_ID)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono placówki domyślnej"));

        model.addAttribute("zajecia", new Zajecia());
        model.addAttribute("placowkaId", domyslnaPlacowka.getId());
        model.addAttribute("placowkaNazwa", domyslnaPlacowka.getNazwa());
        model.addAttribute("zalogowanyPracownik", zalogowanyPracownik);
        model.addAttribute("sale", saleRepo.findAll());
        return "pracownik-zajecia-form";
    }

    // Zapisanie nowych zajęć
    @PostMapping("/save")
    public String zapiszZajecia(
            @RequestParam String temat,
            @RequestParam Long placowkaId,
            @RequestParam String godzinaRozpoczecia,
            @RequestParam String godzinaZakonczenia,
            @RequestParam Long pracownikId,
            @RequestParam(required = false) Long salaId,
            RedirectAttributes redirectAttributes) {

        LocalDateTime start = LocalDateTime.parse(godzinaRozpoczecia);
        LocalDateTime end = LocalDateTime.parse(godzinaZakonczenia);

        if (!end.isAfter(start)) {
            redirectAttributes.addFlashAttribute("error", "Godzina zakończenia musi być późniejsza niż rozpoczęcia.");
            return "redirect:/.../dodaj"; // albo /{id}/edit
        }

        try {
            Placowki placowka = placowkiRepo.findById(placowkaId)
                    .orElseThrow(() -> new RuntimeException("Nie znaleziono placówki"));

            Pracownicy pracownik = pracownicyRepo.findById(pracownikId)
                    .orElseThrow(() -> new RuntimeException("Nie znaleziono pracownika"));

            Long noweIdZajec = zajeciaRepo.findAll().stream()
                    .mapToLong(Zajecia::getId)
                    .max()
                    .orElse(0L) + 1;

            Zajecia zajecia = new Zajecia();
            zajecia.setId(noweIdZajec);
            zajecia.setTemat(temat);
            zajecia.setPlacowkiIdPlacowki(placowka);
            zajeciaRepo.save(zajecia);

            Long noweIdOrg = organizacjaRepo.findAll().stream()
                    .mapToLong(OrganizacjaZajec::getId)
                    .max()
                    .orElse(0L) + 1;

            OrganizacjaZajec organizacja = new OrganizacjaZajec();
            organizacja.setId(noweIdOrg);
            organizacja.setGodzinaRozpoczecia(LocalDateTime.parse(godzinaRozpoczecia));
            organizacja.setGodzinaZakonczenia(LocalDateTime.parse(godzinaZakonczenia));
            organizacja.setPracownicyIdPracownika(pracownik);
            organizacja.setZajeciaIdZajec(zajecia);
            organizacjaRepo.save(organizacja);

            if (salaId != null) {
                Sale sala = saleRepo.findById(salaId)
                        .orElseThrow(() -> new RuntimeException("Nie znaleziono sali"));

                Long noweIdSaliZajeciowej = saleZajecioweRepo.findAll().stream()
                        .mapToLong(SaleZajeciowe::getId)
                        .max()
                        .orElse(0L) + 1;

                SaleZajeciowe salaZajeciowa = new SaleZajeciowe();
                salaZajeciowa.setId(noweIdSaliZajeciowej);
                salaZajeciowa.setSaleIdSali(sala);
                salaZajeciowa.setZajeciaIdZajec(zajecia);
                saleZajecioweRepo.save(salaZajeciowa);
            }

            redirectAttributes.addFlashAttribute("success", "Zajęcia zostały dodane!");
            return "redirect:/pracownik/zajecia";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Błąd: " + e.getMessage());
            return "redirect:/pracownik/zajecia/dodaj";
        }
    }

    // Formularz edycji zajęć
    @GetMapping("/{id}/edit")
    public String edytujZajeciaForm(@PathVariable Long id, Model model) {
        Zajecia zajecia = zajeciaRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono zajęć"));

        // Pobierz zalogowanego pracownika
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        Pracownicy zalogowanyPracownik = pracownicyRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono pracownika"));

        Placowki domyslnaPlacowka = placowkiRepo.findById(DEFAULT_PLACOWKA_ID)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono placówki domyślnej"));

        model.addAttribute("zajecia", zajecia);
        model.addAttribute("placowkaId", domyslnaPlacowka.getId());
        model.addAttribute("placowkaNazwa", domyslnaPlacowka.getNazwa());
        model.addAttribute("zalogowanyPracownik", zalogowanyPracownik);
        model.addAttribute("sale", saleRepo.findAll());

        if (zajecia.getOrganizacjaZajec() != null && !zajecia.getOrganizacjaZajec().isEmpty()) {
            model.addAttribute("organizacja", zajecia.getOrganizacjaZajec().get(0));
        }

        if (zajecia.getSaleZajeciowe() != null && !zajecia.getSaleZajeciowe().isEmpty()) {
            model.addAttribute("aktualnaSala", zajecia.getSaleZajeciowe().get(0).getSaleIdSali());
        }

        return "pracownik-zajecia-form";
    }

    // Aktualizacja zajęć
    @PostMapping("/{id}/update")
    public String aktualizujZajecia(
            @PathVariable Long id,
            @RequestParam String temat,
            @RequestParam Long placowkaId,
            @RequestParam String godzinaRozpoczecia,
            @RequestParam String godzinaZakonczenia,
            @RequestParam Long pracownikId,
            @RequestParam(required = false) Long salaId,
            RedirectAttributes redirectAttributes) {

        LocalDateTime start = LocalDateTime.parse(godzinaRozpoczecia);
        LocalDateTime end = LocalDateTime.parse(godzinaZakonczenia);

        if (!end.isAfter(start)) {
            redirectAttributes.addFlashAttribute("error", "Godzina zakończenia musi być późniejsza niż rozpoczęcia.");
            return "redirect:/.../dodaj"; // albo /{id}/edit
        }

        try {
            Zajecia zajecia = zajeciaRepo.findById(id)
                    .orElseThrow(() -> new RuntimeException("Nie znaleziono zajęć"));

            Placowki placowka = placowkiRepo.findById(placowkaId)
                    .orElseThrow(() -> new RuntimeException("Nie znaleziono placówki"));
            Pracownicy pracownik = pracownicyRepo.findById(pracownikId)
                    .orElseThrow(() -> new RuntimeException("Nie znaleziono pracownika"));

            zajecia.setTemat(temat);
            zajecia.setPlacowkiIdPlacowki(placowka);
            zajeciaRepo.save(zajecia);

            OrganizacjaZajec organizacja;
            if (zajecia.getOrganizacjaZajec() != null && !zajecia.getOrganizacjaZajec().isEmpty()) {
                organizacja = zajecia.getOrganizacjaZajec().get(0);
            } else {
                Long noweIdOrg = organizacjaRepo.findAll().stream()
                        .mapToLong(OrganizacjaZajec::getId)
                        .max()
                        .orElse(0L) + 1;
                organizacja = new OrganizacjaZajec();
                organizacja.setId(noweIdOrg);
                organizacja.setZajeciaIdZajec(zajecia);
            }

            organizacja.setGodzinaRozpoczecia(LocalDateTime.parse(godzinaRozpoczecia));
            organizacja.setGodzinaZakonczenia(LocalDateTime.parse(godzinaZakonczenia));
            organizacja.setPracownicyIdPracownika(pracownik);
            organizacjaRepo.save(organizacja);

            if (zajecia.getSaleZajeciowe() != null && !zajecia.getSaleZajeciowe().isEmpty()) {
                saleZajecioweRepo.deleteAll(zajecia.getSaleZajeciowe());
            }

            if (salaId != null) {
                Sale sala = saleRepo.findById(salaId)
                        .orElseThrow(() -> new RuntimeException("Nie znaleziono sali"));

                Long noweIdSaliZajeciowej = saleZajecioweRepo.findAll().stream()
                        .mapToLong(SaleZajeciowe::getId)
                        .max()
                        .orElse(0L) + 1;

                SaleZajeciowe salaZajeciowa = new SaleZajeciowe();
                salaZajeciowa.setId(noweIdSaliZajeciowej);
                salaZajeciowa.setSaleIdSali(sala);
                salaZajeciowa.setZajeciaIdZajec(zajecia);
                saleZajecioweRepo.save(salaZajeciowa);
            }

            redirectAttributes.addFlashAttribute("success", "Zajęcia zostały zaktualizowane!");
            return "redirect:/pracownik/zajecia";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Błąd: " + e.getMessage());
            return "redirect:/pracownik/zajecia/" + id + "/edit";
        }
    }

    @PostMapping("/{id}/delete")
    @Transactional
    public String usunZajecia(@PathVariable Long id, RedirectAttributes ra) {
        try {
            uczestnictwoRepo.deleteByZajeciaIdZajec_Id(id);
            saleZajecioweRepo.deleteByZajeciaIdZajec_Id(id);
            organizacjaRepo.deleteByZajeciaIdZajec_Id(id);
            zajeciaRepo.deleteById(id);
            ra.addFlashAttribute("success", "Zajęcia zostały usunięte!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Błąd przy usuwaniu: " + e.getMessage());
        }
        return "redirect:/pracownik/zajecia";
    }
}
