package com.example.bada.controller;

import com.example.bada.baza.*;
import com.example.bada.repozytoria.*;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/pracownik/wydarzenia")
public class PracownikWydarzeniaController {

    @Autowired private wydarzenia_repo wydarzeniaRepo;
    @Autowired private placowki_repo placowkiRepo;
    @Autowired private organizatorzy_repo organizatorzyRepo;
    @Autowired private pracownicy_repo pracownicyRepo;
    @Autowired private uczestnictwo_w_wydarzeniach_repo uczestnictwoWydarzeniaRepo;
    @Autowired private sale_repo saleRepo;
    @Autowired private przestrzen_wydarzeniowa_repo przestrzenRepo;

    @PersistenceContext
    private EntityManager entityManager;

    private static final Long DEFAULT_PLACOWKA_ID = 1L;

    // Lista wszystkich wydarzeń
    @GetMapping
    public String listaWydarzen(Model model) {
        List<Wydarzenia> wydarzenia = wydarzeniaRepo.findAll();

        for (Wydarzenia w : wydarzenia) {
            if (w.getPlacowkiIdPlacowki() != null) {
                w.getPlacowkiIdPlacowki().getNazwa();
            }
            if (w.getOrganizatorzy() != null && !w.getOrganizatorzy().isEmpty()) {
                w.getOrganizatorzy().get(0).getNazwaOrganizatora();
            }
        }

        model.addAttribute("wydarzenia", wydarzenia);
        return "pracownik-wydarzenia";
    }

    // Formularz dodawania nowego wydarzenia
    @GetMapping("/dodaj")
    public String dodajWydarzenieForm(Model model) {
        // Pobierz zalogowanego pracownika
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        Pracownicy zalogowanyPracownik = pracownicyRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono pracownika"));

        Placowki domyslnaPlacowka = placowkiRepo.findById(DEFAULT_PLACOWKA_ID)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono placówki domyślnej"));

        model.addAttribute("wydarzenie", new Wydarzenia());
        model.addAttribute("placowkaId", domyslnaPlacowka.getId());
        model.addAttribute("placowkaNazwa", domyslnaPlacowka.getNazwa());
        model.addAttribute("zalogowanyPracownik", zalogowanyPracownik);
        model.addAttribute("sale", saleRepo.findAll());
        return "pracownik-wydarzenia-form";
    }

    // Zapisanie nowego wydarzenia
    @PostMapping("/save")
    public String zapiszWydarzenie(
            @RequestParam String planWydarzenia,
            @RequestParam Long placowkaId,
            @RequestParam String dataWydarzenia,
            @RequestParam(required = false) Long cenaWejscia,
            @RequestParam String numerTelefonu,
            @RequestParam(required = false) String emailOrganizatora,
            @RequestParam(required = false) Long salaId,
            RedirectAttributes redirectAttributes) {

        try {
            if (!numerTelefonu.matches("\\d{9}")) {
                redirectAttributes.addFlashAttribute("error", "Numer telefonu musi mieć dokładnie 9 cyfr.");
                return "redirect:/pracownik/wydarzenia/dodaj";
            }

            // Pobierz zalogowanego pracownika
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String email = auth.getName();
            Pracownicy zalogowanyPracownik = pracownicyRepo.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Nie znaleziono pracownika"));

            Placowki placowka = placowkiRepo.findById(placowkaId)
                    .orElseThrow(() -> new RuntimeException("Nie znaleziono placówki"));

            Long noweIdWydarzenia = wydarzeniaRepo.findAll().stream()
                    .mapToLong(Wydarzenia::getId)
                    .max()
                    .orElse(0L) + 1;

            Wydarzenia wydarzenie = new Wydarzenia();
            wydarzenie.setId(noweIdWydarzenia);
            wydarzenie.setPlanWydarzenia(planWydarzenia);
            wydarzenie.setDataWydarzenia(LocalDate.parse(dataWydarzenia));
            wydarzenie.setCenaWejscia(cenaWejscia != null ? cenaWejscia : 0L);
            wydarzenie.setPlacowkiIdPlacowki(placowka);
            wydarzeniaRepo.save(wydarzenie);

            Long noweIdOrganizatora = organizatorzyRepo.findAll().stream()
                    .mapToLong(Organizatorzy::getId)
                    .max()
                    .orElse(0L) + 1;

            // Nazwa organizatora to imię i nazwisko zalogowanego pracownika
            String nazwaOrganizatora = zalogowanyPracownik.getImie() + " " + zalogowanyPracownik.getNazwisko();

            Organizatorzy organizator = new Organizatorzy();
            organizator.setId(noweIdOrganizatora);
            organizator.setNazwaOrganizatora(nazwaOrganizatora);
            organizator.setNumerTelefonu(numerTelefonu);
            organizator.setEmail(emailOrganizatora);
            organizator.setWydarzeniaIdWydarzenia(wydarzenie);
            organizatorzyRepo.save(organizator);

            if (salaId != null) {
                Sale sala = saleRepo.findById(salaId)
                        .orElseThrow(() -> new RuntimeException("Nie znaleziono sali"));

                Long noweIdPrzestrzeni = przestrzenRepo.findAll().stream()
                        .mapToLong(PrzestrzenWydarzeniowa::getId)
                        .max()
                        .orElse(0L) + 1;

                PrzestrzenWydarzeniowa przestrzen = new PrzestrzenWydarzeniowa();
                przestrzen.setId(noweIdPrzestrzeni);
                przestrzen.setSaleIdSali(sala);
                przestrzen.setWydarzeniaIdWydarzenia(wydarzenie);
                przestrzenRepo.save(przestrzen);
            }

            redirectAttributes.addFlashAttribute("success", "Wydarzenie zostało dodane!");
            return "redirect:/pracownik/wydarzenia";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Błąd: " + e.getMessage());
            return "redirect:/pracownik/wydarzenia/dodaj";
        }
    }

    // Formularz edycji wydarzenia
    @GetMapping("/{id}/edit")
    public String edytujWydarzenieForm(@PathVariable Long id, Model model) {
        Wydarzenia wydarzenie = wydarzeniaRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono wydarzenia"));

        // Pobierz zalogowanego pracownika
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        Pracownicy zalogowanyPracownik = pracownicyRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono pracownika"));

        Placowki domyslnaPlacowka = placowkiRepo.findById(DEFAULT_PLACOWKA_ID)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono placówki domyślnej"));

        model.addAttribute("wydarzenie", wydarzenie);
        model.addAttribute("placowkaId", domyslnaPlacowka.getId());
        model.addAttribute("placowkaNazwa", domyslnaPlacowka.getNazwa());
        model.addAttribute("zalogowanyPracownik", zalogowanyPracownik);
        model.addAttribute("sale", saleRepo.findAll());

        if (wydarzenie.getOrganizatorzy() != null && !wydarzenie.getOrganizatorzy().isEmpty()) {
            model.addAttribute("organizator", wydarzenie.getOrganizatorzy().get(0));
        }

        if (wydarzenie.getPrzestrzenWydarzeniowa() != null && !wydarzenie.getPrzestrzenWydarzeniowa().isEmpty()) {
            model.addAttribute("aktualnaSala", wydarzenie.getPrzestrzenWydarzeniowa().get(0).getSaleIdSali());
        }

        return "pracownik-wydarzenia-form";
    }

    // Aktualizacja wydarzenia
    @PostMapping("/{id}/update")
    public String aktualizujWydarzenie(
            @PathVariable Long id,
            @RequestParam String planWydarzenia,
            @RequestParam Long placowkaId,
            @RequestParam String dataWydarzenia,
            @RequestParam(required = false) Long cenaWejscia,
            @RequestParam String numerTelefonu,
            @RequestParam(required = false) String emailOrganizatora,
            @RequestParam(required = false) Long salaId,
            RedirectAttributes redirectAttributes) {

        try {
            if (!numerTelefonu.matches("\\d{9}")) {
                redirectAttributes.addFlashAttribute("error", "Numer telefonu musi mieć dokładnie 9 cyfr.");
                return "redirect:/pracownik/wydarzenia/" + id + "/edit";
            }

            // Pobierz zalogowanego pracownika
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String email = auth.getName();
            Pracownicy zalogowanyPracownik = pracownicyRepo.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Nie znaleziono pracownika"));

            Wydarzenia wydarzenie = wydarzeniaRepo.findById(id)
                    .orElseThrow(() -> new RuntimeException("Nie znaleziono wydarzenia"));

            Placowki placowka = placowkiRepo.findById(placowkaId)
                    .orElseThrow(() -> new RuntimeException("Nie znaleziono placówki"));

            wydarzenie.setPlanWydarzenia(planWydarzenia);
            wydarzenie.setDataWydarzenia(LocalDate.parse(dataWydarzenia));
            wydarzenie.setCenaWejscia(cenaWejscia != null ? cenaWejscia : 0L);
            wydarzenie.setPlacowkiIdPlacowki(placowka);
            wydarzeniaRepo.save(wydarzenie);

            // Nazwa organizatora to imię i nazwisko zalogowanego pracownika
            String nazwaOrganizatora = zalogowanyPracownik.getImie() + " " + zalogowanyPracownik.getNazwisko();

            Organizatorzy organizator;
            if (wydarzenie.getOrganizatorzy() != null && !wydarzenie.getOrganizatorzy().isEmpty()) {
                organizator = wydarzenie.getOrganizatorzy().get(0);
            } else {
                Long noweIdOrganizatora = organizatorzyRepo.findAll().stream()
                        .mapToLong(Organizatorzy::getId)
                        .max()
                        .orElse(0L) + 1;
                organizator = new Organizatorzy();
                organizator.setId(noweIdOrganizatora);
                organizator.setWydarzeniaIdWydarzenia(wydarzenie);
            }

            organizator.setNazwaOrganizatora(nazwaOrganizatora);
            organizator.setNumerTelefonu(numerTelefonu);
            organizator.setEmail(emailOrganizatora);
            organizatorzyRepo.save(organizator);

            if (wydarzenie.getPrzestrzenWydarzeniowa() != null && !wydarzenie.getPrzestrzenWydarzeniowa().isEmpty()) {
                przestrzenRepo.deleteAll(wydarzenie.getPrzestrzenWydarzeniowa());
            }

            if (salaId != null) {
                Sale sala = saleRepo.findById(salaId)
                        .orElseThrow(() -> new RuntimeException("Nie znaleziono sali"));

                Long noweIdPrzestrzeni = przestrzenRepo.findAll().stream()
                        .mapToLong(PrzestrzenWydarzeniowa::getId)
                        .max()
                        .orElse(0L) + 1;

                PrzestrzenWydarzeniowa przestrzen = new PrzestrzenWydarzeniowa();
                przestrzen.setId(noweIdPrzestrzeni);
                przestrzen.setSaleIdSali(sala);
                przestrzen.setWydarzeniaIdWydarzenia(wydarzenie);
                przestrzenRepo.save(przestrzen);
            }

            redirectAttributes.addFlashAttribute("success", "Wydarzenie zostało zaktualizowane!");
            return "redirect:/pracownik/wydarzenia";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Błąd: " + e.getMessage());
            return "redirect:/pracownik/wydarzenia/" + id + "/edit";
        }
    }


    @PostMapping("/{id}/delete")
    @Transactional
    public String usunWydarzenie(@PathVariable("id") Long wydarzenieId, RedirectAttributes ra) {
        try {

            int obsluga = entityManager.createNativeQuery(
                            "DELETE FROM OBSLUGA_WYDARZEN WHERE WYDARZENIA_ID_WYDARZENIA = ?1")
                    .setParameter(1, wydarzenieId)
                    .executeUpdate();

            // 1. Usuń uczestnictwo
            int uczestnictwo = entityManager.createNativeQuery(
                            "DELETE FROM UCZESTNICTWO_W_WYDARZENIACH WHERE WYDARZENIA_ID_WYDARZENIA = ?1")
                    .setParameter(1, wydarzenieId)
                    .executeUpdate();

            // 2. Usuń przestrzenie - POPRAWIONA NAZWA TABELI!
            int przestrzenie = entityManager.createNativeQuery(
                            "DELETE FROM PRZESTRZEN_WYDARZENIOWA WHERE WYDARZENIA_ID_WYDARZENIA = ?1")
                    .setParameter(1, wydarzenieId)
                    .executeUpdate();

            // 3. Usuń organizatorów
            int organizatorzy = entityManager.createNativeQuery(
                            "DELETE FROM ORGANIZATORZY WHERE WYDARZENIA_ID_WYDARZENIA = ?1")
                    .setParameter(1, wydarzenieId)
                    .executeUpdate();

            // 4. Usuń wydarzenie
            int wydarzenie = entityManager.createNativeQuery(
                            "DELETE FROM WYDARZENIA WHERE ID_WYDARZENIA = ?1")
                    .setParameter(1, wydarzenieId)
                    .executeUpdate();

            ra.addFlashAttribute("success", "Wydarzenie zostało usunięte!");

        } catch (Exception e) {

            ra.addFlashAttribute("error", "Błąd: " + e.getMessage());
        }

        return "redirect:/pracownik/wydarzenia";
    }
}