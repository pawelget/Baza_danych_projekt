package com.example.bada.repozytoria;

import com.example.bada.baza.PrzestrzenWydarzeniowa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface przestrzen_wydarzeniowa_repo extends JpaRepository<PrzestrzenWydarzeniowa, Long> {

    @Modifying
    @Query(value = "DELETE FROM PRZESTRZEN_WYDARZENIOWA WHERE WYDARZENIA_ID_WYDARZENIA = :wydarzenieId", nativeQuery = true)
    void deleteByWydarzenieId(@Param("wydarzenieId") Long wydarzenieId);
}