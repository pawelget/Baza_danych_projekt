package com.example.bada.controller;

import com.example.bada.Service.WydarzeniaService;
import com.example.bada.Service.ZajeciaService;
import com.example.bada.baza.Klienci;
import com.example.bada.Service.KlienciService;
import com.example.bada.baza.Wydarzenia;
import com.example.bada.baza.Zajecia;
import com.example.bada.baza.UczestnictwoWZajeciach;
import com.example.bada.repozytoria.uczestnictwo_w_zajeciach_repo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
public class userPanelController {

    @Autowired
    private KlienciService klienciService;

    @Autowired
    private ZajeciaService zajeciaService;

    @Autowired
    private uczestnictwo_w_zajeciach_repo uczestnictwoRepo;

    @GetMapping("/mojeDane")
    public String mojeDane(Model model, Principal principal) {
        if (principal != null) {
            String email = principal.getName();
            Klienci klient = klienciService.findByEmail(email);
            model.addAttribute("klient", klient);
        }
        return "mojeDane";
    }

    // Strona z dostępnymi zajęciami
    @GetMapping("/zajecia/zapiszSie")
    public String zapiszNaZajecia(Model model, Principal principal) {
        List<Zajecia> zajecia = zajeciaService.getAllZajecia();
        model.addAttribute("zajecia", zajecia);

        if (principal != null) {
            Klienci klient = klienciService.findByEmail(principal.getName());
            model.addAttribute("klient", klient);

            // Pobierz ID zajęć, na które użytkownik jest już zapisany
            List<UczestnictwoWZajeciach> mojeUczestnictwa = uczestnictwoRepo.findByKlientId(klient.getId());
            Set<Long> juzZapisaneIds = mojeUczestnictwa.stream()
                    .map(u -> u.getZajeciaIdZajec().getId())
                    .collect(Collectors.toSet());

            model.addAttribute("juzZapisaneIds", juzZapisaneIds);
        }

        return "zapiszNaZajecia";
    }

    // Zapisz na zajęcia (POST)
    @PostMapping("/zajecia/zapisz")
    public String zapiszNaZajeciaPost(@RequestParam Long zajeciaId, Principal principal, RedirectAttributes redirectAttributes) {
        if (principal != null) {
            Klienci klient = klienciService.findByEmail(principal.getName());

            boolean sukces = zajeciaService.zapiszNaZajecia(klient, zajeciaId);

            if (sukces) {
                redirectAttributes.addFlashAttribute("success", "Pomyślnie zapisano na zajęcia!");
            } else {
                redirectAttributes.addFlashAttribute("error", "Jesteś już zapisany na te zajęcia lub zajęcia nie istnieją.");
            }
        }

        return "redirect:/zajecia/zapiszSie";
    }

    @PostMapping("/zajecia/wypisz")
    public String wypiszZZajec(@RequestParam Long zajeciaId, Principal principal, RedirectAttributes ra) {
        if (principal == null) return "redirect:/login";

        Klienci klient = klienciService.findByEmail(principal.getName());
        if (klient == null) {
            ra.addFlashAttribute("error", "Nie znaleziono zalogowanego klienta.");
            return "redirect:/zajecia/moje";
        }

        boolean ok = zajeciaService.wypiszZZajec(klient.getId(), zajeciaId);
        if (ok) ra.addFlashAttribute("success", "Wypisano z zajęć.");
        else ra.addFlashAttribute("error", "Nie jesteś zapisany/a na te zajęcia.");

        return "redirect:/zajecia/moje";
    }

    // Moje zajęcia
    @GetMapping("/zajecia/moje")
    public String mojeZajecia(Model model, Principal principal) {
        if (principal != null) {
            Klienci klient = klienciService.findByEmail(principal.getName());
            List<Zajecia> mojeZajecia = zajeciaService.getZajeciaKlienta(klient.getId());

            // Sortowanie - upewnij się że lista jest mutowalna
            List<Zajecia> posortowaneZajecia = new ArrayList<>(mojeZajecia);

            posortowaneZajecia.sort((z1, z2) -> {
                LocalDateTime data1 = null;
                LocalDateTime data2 = null;

                if (z1.getOrganizacjaZajec() != null && !z1.getOrganizacjaZajec().isEmpty()) {
                    data1 = z1.getOrganizacjaZajec().get(0).getGodzinaRozpoczecia();
                }
                if (z2.getOrganizacjaZajec() != null && !z2.getOrganizacjaZajec().isEmpty()) {
                    data2 = z2.getOrganizacjaZajec().get(0).getGodzinaRozpoczecia();
                }

                if (data1 == null && data2 == null) return 0;
                if (data1 == null) return 1;
                if (data2 == null) return -1;

                int wynik = data1.compareTo(data2);
                System.out.println("Porównuję: " + z1.getTemat() + " (" + data1 + ") vs " + z2.getTemat() + " (" + data2 + ") = " + wynik);
                return wynik;
            });

            // Sprawdź najbliższe zajęcia (w ciągu 3 dni)
            LocalDateTime teraz = LocalDateTime.now();
            LocalDateTime za3Dni = teraz.plusDays(4);

            List<Zajecia> bliskieZajecia = new ArrayList<>();
            Zajecia najblizszeZajecia = null;
            long dniDoZajec = -1;

            for (Zajecia z : posortowaneZajecia) {
                if (z.getOrganizacjaZajec() != null && !z.getOrganizacjaZajec().isEmpty()) {
                    LocalDateTime dataZajec = z.getOrganizacjaZajec().get(0).getGodzinaRozpoczecia();

                    if (dataZajec.isAfter(teraz) && (dataZajec.isBefore(za3Dni) || dataZajec.isEqual(za3Dni))) {
                        bliskieZajecia.add(z); // Dodaj do listy bliskich zajęć

                        long dni = java.time.temporal.ChronoUnit.DAYS.between(teraz, dataZajec);

                        if (najblizszeZajecia == null || dataZajec.isBefore(
                                najblizszeZajecia.getOrganizacjaZajec().get(0).getGodzinaRozpoczecia())) {
                            najblizszeZajecia = z;
                            dniDoZajec = dni;
                        }
                    }
                }
            }

            model.addAttribute("mojeZajecia", posortowaneZajecia);
            model.addAttribute("bliskieZajecia", bliskieZajecia); // NOWE
            model.addAttribute("najblizszeZajecia", najblizszeZajecia);
            model.addAttribute("dniDoZajec", dniDoZajec);
        }

        return "mojeZajecia";
    }

    @Autowired
    private WydarzeniaService wydarzeniaService;

    // Strona z dostępnymi wydarzeniami
    @GetMapping("/wydarzenia/zapiszSie")
    public String zapiszNaWydarzenie(Model model, Principal principal) {
        List<Wydarzenia> wydarzenia = wydarzeniaService.getAllWydarzenia();
        model.addAttribute("wydarzenia", wydarzenia);

        if (principal != null) {
            Klienci klient = klienciService.findByEmail(principal.getName());
            model.addAttribute("klient", klient);

            // Pobierz ID wydarzeń na które klient jest już zapisany
            List<Long> juzZapisaneIds = wydarzeniaService.getWydarzeniaKlienta(klient.getId())
                    .stream()
                    .map(Wydarzenia::getId)
                    .collect(Collectors.toList());
            model.addAttribute("juzZapisaneIds", juzZapisaneIds);
        }

        return "zapiszNaWydarzenie";
    }

    @PostMapping("/wydarzenia/wypisz")
    public String wypiszZWydarzenia(@RequestParam Long wydarzeniaId, RedirectAttributes ra) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Klienci klient = klienciService.findByEmail(email);

        if (klient == null) {
            ra.addFlashAttribute("error", "Nie znaleziono zalogowanego klienta.");
            return "redirect:/wydarzenia/moje";
        }

        // Sprawdź czy wydarzenie jest płatne PRZED wypisaniem
        boolean jestPlatne = wydarzeniaService.czyWydarzeniePlatne(wydarzeniaId);
        Long cena = wydarzeniaService.getCenaWydarzenia(wydarzeniaId);

        boolean ok = wydarzeniaService.wypiszZWydarzenia(klient.getId(), wydarzeniaId);

        if (ok) {
            if (jestPlatne && cena > 0) {
                ra.addFlashAttribute("success", "Wypisano z wydarzenia. Kwota " + cena + " zł zostanie zwrócona na Twoje konto.");
            } else {
                ra.addFlashAttribute("success", "Wypisano z wydarzenia.");
            }
        } else {
            ra.addFlashAttribute("error", "Nie jesteś zapisany/a na to wydarzenie.");
        }

        return "redirect:/wydarzenia/moje";
    }

    // Zapisz na wydarzenie (POST)
    @PostMapping("/wydarzenia/zapisz")
    public String zapiszNaWydarzeniePost(@RequestParam Long wydarzeniaId,
                                         Principal principal,
                                         RedirectAttributes redirectAttributes) {
        if (principal != null) {
            Klienci klient = klienciService.findByEmail(principal.getName());

            boolean sukces = wydarzeniaService.zapiszNaWydarzenie(klient, wydarzeniaId);

            if (sukces) {
                redirectAttributes.addFlashAttribute("success", "Pomyślnie zapisano na wydarzenie!");
            } else {
                redirectAttributes.addFlashAttribute("error", "Jesteś już zapisany na to wydarzenie lub wydarzenie nie istnieje.");
            }
        }

        return "redirect:/wydarzenia/zapiszSie";
    }

    // Moje wydarzenia
    // Moje wydarzenia
    @GetMapping("/wydarzenia/moje")
    public String mojeWydarzenia(Model model, Principal principal) {
        if (principal != null) {
            Klienci klient = klienciService.findByEmail(principal.getName());
            List<Wydarzenia> mojeWydarzenia = wydarzeniaService.getWydarzeniaKlienta(klient.getId());

            // Sortowanie - upewnij się że lista jest mutowalna
            List<Wydarzenia> posortowaneWydarzenia = new ArrayList<>(mojeWydarzenia);

            posortowaneWydarzenia.sort((w1, w2) -> {
                LocalDate data1 = w1.getDataWydarzenia();
                LocalDate data2 = w2.getDataWydarzenia();

                if (data1 == null && data2 == null) return 0;
                if (data1 == null) return 1;
                if (data2 == null) return -1;

                return data1.compareTo(data2);
            });

            // Sprawdź najbliższe wydarzenia (w ciągu 7 dni)
            LocalDate dzisiaj = LocalDate.now();
            LocalDate za7Dni = dzisiaj.plusDays(7);

            Wydarzenia najblizszeWydarzenie = null;
            long dniDoWydarzenia = -1;

            for (Wydarzenia w : posortowaneWydarzenia) {
                if (w.getDataWydarzenia() != null) {
                    LocalDate dataWydarzenia = w.getDataWydarzenia();

                    if ((dataWydarzenia.isAfter(dzisiaj) || dataWydarzenia.isEqual(dzisiaj)) &&
                            (dataWydarzenia.isBefore(za7Dni) || dataWydarzenia.isEqual(za7Dni))) {

                        long dni = java.time.temporal.ChronoUnit.DAYS.between(dzisiaj, dataWydarzenia);

                        if (najblizszeWydarzenie == null ||
                                dataWydarzenia.isBefore(najblizszeWydarzenie.getDataWydarzenia())) {
                            najblizszeWydarzenie = w;
                            dniDoWydarzenia = dni;
                        }
                    }
                }
            }

            model.addAttribute("mojeWydarzenia", posortowaneWydarzenia);
            model.addAttribute("najblizszeWydarzenie", najblizszeWydarzenie);
            model.addAttribute("dniDoWydarzenia", dniDoWydarzenia);
        }

        return "mojeWydarzenia";
    }

    // Strona płatności
    @GetMapping("/wydarzenia/platnosc/{wydarzeniaId}")
    public String platnoscZaWydarzenie(@PathVariable Long wydarzeniaId, Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }

        Wydarzenia wydarzenie = wydarzeniaService.getAllWydarzenia().stream()
                .filter(w -> w.getId().equals(wydarzeniaId))
                .findFirst()
                .orElse(null);

        if (wydarzenie == null) {
            return "redirect:/wydarzenia/zapiszSie";
        }

        Klienci klient = klienciService.findByEmail(principal.getName());

        model.addAttribute("wydarzenie", wydarzenie);
        model.addAttribute("klient", klient);

        return "platnoscWydarzenie";
    }

    // Przetwórz płatność i zapisz na wydarzenie
    // Przetwórz płatność i zapisz na wydarzenie
    @PostMapping("/wydarzenia/platnosc/potwierdz")
    public String potwierdzPlatnosc(@RequestParam Long wydarzeniaId,
                                    Principal principal,
                                    RedirectAttributes redirectAttributes) {
        if (principal != null) {
            Klienci klient = klienciService.findByEmail(principal.getName());

            // Tutaj normalnie byłaby integracja z systemem płatności (Stripe, PayU, etc.)
            // Na razie symulujemy sukces płatności

            boolean sukces = wydarzeniaService.zapiszNaWydarzenie(klient, wydarzeniaId);

            if (sukces) {
                redirectAttributes.addFlashAttribute("success", "Płatność przebiegła pomyślnie! Zostałeś zapisany na wydarzenie.");
            } else {
                redirectAttributes.addFlashAttribute("error", "Nie udało się zapisać na wydarzenie.");
            }
        }

        return "redirect:/wydarzenia/zapiszSie";  // zmienione z /wydarzenia/moje
    }
}

