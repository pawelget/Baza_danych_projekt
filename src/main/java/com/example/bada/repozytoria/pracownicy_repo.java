package com.example.bada.repozytoria;

import com.example.bada.baza.Pracownicy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface pracownicy_repo extends JpaRepository<Pracownicy, Long> {
    Optional<Pracownicy> findByEmail(String email);
}