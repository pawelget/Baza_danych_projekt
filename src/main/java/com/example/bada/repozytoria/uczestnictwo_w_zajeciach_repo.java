package com.example.bada.repozytoria;

import com.example.bada.baza.UczestnictwoWZajeciach;
import com.example.bada.baza.UczestnictwoWZajeciachId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface uczestnictwo_w_zajeciach_repo extends JpaRepository<UczestnictwoWZajeciach, UczestnictwoWZajeciachId> {

    // Znajdź wszystkie zajęcia danego klienta
    @Query("SELECT u FROM UczestnictwoWZajeciach u WHERE u.klienciIdKlienta.id = :klientId")
    List<UczestnictwoWZajeciach> findByKlientId(@Param("klientId") Long klientId);

    // Sprawdź czy klient jest już zapisany na dane zajęcia
    boolean existsByKlienciIdKlienta_IdAndZajeciaIdZajec_Id(Long klientId, Long zajeciaId);
    void deleteByZajeciaIdZajec_Id(Long zajeciaId);
    void deleteByKlienciIdKlienta_IdAndZajeciaIdZajec_Id(Long klientId, Long zajeciaId);
}