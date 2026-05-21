package com.example.bada.Service;

import com.example.bada.baza.Klienci;
import com.example.bada.baza.Wydarzenia;
import com.example.bada.baza.UczestnictwoWWydarzeniach;
import com.example.bada.baza.UczestnictwoWWydarzeniachId;
import com.example.bada.repozytoria.wydarzenia_repo;
import com.example.bada.repozytoria.uczestnictwo_w_wydarzeniach_repo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class WydarzeniaService {

    @Autowired
    private wydarzenia_repo wydarzeniaRepository;

    @Autowired
    private uczestnictwo_w_wydarzeniach_repo uczestnictwoRepository;

    @Transactional
    public boolean wypiszZWydarzenia(Long klientId, Long wydarzeniaId) {
        if (!uczestnictwoRepository.existsByKlienciIdKlienta_IdAndWydarzeniaIdWydarzenia_Id(klientId, wydarzeniaId)) {
            return false;
        }
        uczestnictwoRepository.deleteByKlienciIdKlienta_IdAndWydarzeniaIdWydarzenia_Id(klientId, wydarzeniaId);
        return true;
    }

    // Nowa metoda - sprawdza czy wydarzenie jest płatne
    public boolean czyWydarzeniePlatne(Long wydarzeniaId) {
        Wydarzenia wydarzenie = wydarzeniaRepository.findById(wydarzeniaId).orElse(null);
        return wydarzenie != null && wydarzenie.getCenaWejscia() != null && wydarzenie.getCenaWejscia() > 0;
    }

    // Nowa metoda - pobiera cenę wydarzenia
    public Long getCenaWydarzenia(Long wydarzeniaId) {
        Wydarzenia wydarzenie = wydarzeniaRepository.findById(wydarzeniaId).orElse(null);
        return wydarzenie != null ? wydarzenie.getCenaWejscia() : 0L;
    }

    @Transactional(readOnly = true)
    public List<Wydarzenia> getAllWydarzenia() {
        List<Wydarzenia> wydarzenia = wydarzeniaRepository.findAll();
        wydarzenia.forEach(w -> {
            w.getPlacowkiIdPlacowki().getNazwa();
            if (w.getPrzestrzenWydarzeniowa() != null) {
                w.getPrzestrzenWydarzeniowa().size();
            }
            if (w.getOrganizatorzy() != null) {
                w.getOrganizatorzy().size();
            }
        });
        return wydarzenia;
    }

    @Transactional(readOnly = true)
    public List<Wydarzenia> getWydarzeniaKlienta(Long klientId) {
        List<Wydarzenia> wydarzenia = uczestnictwoRepository.findByKlientId(klientId)
                .stream()
                .map(UczestnictwoWWydarzeniach::getWydarzeniaIdWydarzenia)
                .collect(Collectors.toList());

        wydarzenia.forEach(w -> {
            w.getPlacowkiIdPlacowki().getNazwa();
            if (w.getPrzestrzenWydarzeniowa() != null) {
                w.getPrzestrzenWydarzeniowa().forEach(p -> p.getSaleIdSali().getNumerSali());
            }
            if (w.getOrganizatorzy() != null) {
                w.getOrganizatorzy().size();
            }
        });

        return wydarzenia;
    }

    public boolean zapiszNaWydarzenie(Klienci klient, Long wydarzeniaId) {
        if (uczestnictwoRepository.existsByKlienciIdKlienta_IdAndWydarzeniaIdWydarzenia_Id(klient.getId(), wydarzeniaId)) {
            return false;
        }

        Wydarzenia wydarzenie = wydarzeniaRepository.findById(wydarzeniaId).orElse(null);
        if (wydarzenie == null) {
            return false;
        }

        UczestnictwoWWydarzeniach uczestnictwo = new UczestnictwoWWydarzeniach();

        UczestnictwoWWydarzeniachId id = new UczestnictwoWWydarzeniachId();
        id.setKlienciIdKlienta(klient.getId());
        id.setWydarzeniaIdWydarzenia(wydarzeniaId);

        uczestnictwo.setId(id);
        uczestnictwo.setKlienciIdKlienta(klient);
        uczestnictwo.setWydarzeniaIdWydarzenia(wydarzenie);

        uczestnictwoRepository.save(uczestnictwo);
        return true;
    }
}