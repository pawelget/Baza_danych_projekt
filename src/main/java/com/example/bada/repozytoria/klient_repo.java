package com.example.bada.repozytoria;

import com.example.bada.baza.Klienci;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

public interface klient_repo extends JpaRepository<Klienci,Long> {
    Optional<Klienci> findByEmail(String email);
}
