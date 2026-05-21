package com.example.bada.Service;

import com.example.bada.baza.Klienci;
import com.example.bada.baza.Zajecia;
import com.example.bada.baza.UczestnictwoWZajeciach;
import com.example.bada.baza.UczestnictwoWZajeciachId;
import com.example.bada.repozytoria.zajecia_repo;
import com.example.bada.repozytoria.uczestnictwo_w_zajeciach_repo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ZajeciaService {

    @Autowired
    private zajecia_repo zajeciaRepository;

    @Autowired
    private uczestnictwo_w_zajeciach_repo uczestnictwoRepository;

    // Pobierz wszystkie dostępne zajęcia
    @Transactional(readOnly = true)
    public List<Zajecia> getAllZajecia() {
        List<Zajecia> zajecia = zajeciaRepository.findAll();
        // Force load lazy relationships
        zajecia.forEach(z -> {
            z.getPlacowkiIdPlacowki().getNazwa();
            if (z.getOrganizacjaZajec() != null) {
                z.getOrganizacjaZajec().size();
            }
        });
        return zajecia;
    }

    // Pobierz zajęcia klienta
    @Transactional(readOnly = true)
    public List<Zajecia> getZajeciaKlienta(Long klientId) {
        List<Zajecia> zajecia = uczestnictwoRepository.findByKlientId(klientId)
                .stream()
                .map(UczestnictwoWZajeciach::getZajeciaIdZajec)
                .collect(Collectors.toCollection(ArrayList::new));  // ZMIENIONE - użyj ArrayList

        // Force load lazy relationships
        zajecia.forEach(z -> {
            z.getPlacowkiIdPlacowki().getNazwa();
            if (z.getOrganizacjaZajec() != null) {
                z.getOrganizacjaZajec().size();
            }
            if (z.getSaleZajeciowe() != null) {
                z.getSaleZajeciowe().forEach(s -> s.getSaleIdSali().getNumerSali());
            }
        });

        return zajecia;
    }
    @Transactional
    public boolean wypiszZZajec(Long klientId, Long zajeciaId) {
        if (!uczestnictwoRepository.existsByKlienciIdKlienta_IdAndZajeciaIdZajec_Id(klientId, zajeciaId)) {
            return false;
        }
        uczestnictwoRepository.deleteByKlienciIdKlienta_IdAndZajeciaIdZajec_Id(klientId, zajeciaId);
        return true;
    }

    // Zapisz klienta na zajęcia
    public boolean zapiszNaZajecia(Klienci klient, Long zajeciaId) {
        // Sprawdź czy już zapisany
        if (uczestnictwoRepository.existsByKlienciIdKlienta_IdAndZajeciaIdZajec_Id(klient.getId(), zajeciaId)) {
            return false; // już zapisany
        }

        Zajecia zajecia = zajeciaRepository.findById(zajeciaId).orElse(null);
        if (zajecia == null) {
            return false;
        }

        UczestnictwoWZajeciach uczestnictwo = new UczestnictwoWZajeciach();

        UczestnictwoWZajeciachId id = new UczestnictwoWZajeciachId();
        id.setKlienciIdKlienta(klient.getId());
        id.setZajeciaIdZajec(zajeciaId);

        uczestnictwo.setId(id);
        uczestnictwo.setKlienciIdKlienta(klient);
        uczestnictwo.setZajeciaIdZajec(zajecia);

        uczestnictwoRepository.save(uczestnictwo);
        return true;
    }
}