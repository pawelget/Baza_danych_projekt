package com.example.bada.repozytoria;

import com.example.bada.baza.Uzytkownik;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface uzytkownik_repo extends JpaRepository<Uzytkownik, Long> {
    Optional<Uzytkownik> findByEmail(String email);
    Optional<Uzytkownik> findByKlient_Id(Long klientId);
}
