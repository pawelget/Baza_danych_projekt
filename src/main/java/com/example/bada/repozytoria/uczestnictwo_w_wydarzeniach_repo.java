package com.example.bada.repozytoria;

import com.example.bada.baza.UczestnictwoWWydarzeniach;
import com.example.bada.baza.UczestnictwoWWydarzeniachId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface uczestnictwo_w_wydarzeniach_repo extends JpaRepository<UczestnictwoWWydarzeniach, UczestnictwoWWydarzeniachId> {

    @Query("SELECT u FROM UczestnictwoWWydarzeniach u WHERE u.klienciIdKlienta.id = :klientId")
    List<UczestnictwoWWydarzeniach> findByKlientId(@Param("klientId") Long klientId);

    boolean existsByKlienciIdKlienta_IdAndWydarzeniaIdWydarzenia_Id(Long klientId, Long wydarzeniaId);
    void deleteByKlienciIdKlienta_IdAndWydarzeniaIdWydarzenia_Id(Long klientId, Long wydarzeniaId);

    @Modifying
    @Query(value = "DELETE FROM UCZESTNICTWO_W_WYDARZENIACH WHERE WYDARZENIA_ID_WYDARZENIA = :wydarzenieId", nativeQuery = true)
    void deleteByWydarzenieId(@Param("wydarzenieId") Long wydarzenieId);

}