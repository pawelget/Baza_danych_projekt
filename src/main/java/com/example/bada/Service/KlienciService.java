package com.example.bada.Service;

import com.example.bada.baza.Klienci;
import com.example.bada.repozytoria.klient_repo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class KlienciService {

    @Autowired
    private klient_repo klientRepo;

    public Klienci findByEmail(String email) {
        Optional<Klienci> klientOpt = klientRepo.findByEmail(email);
        return klientOpt.orElse(null);
    }}