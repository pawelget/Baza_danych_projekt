package com.example.bada.repozytoria;

import com.example.bada.baza.Organizatorzy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface organizatorzy_repo extends JpaRepository<Organizatorzy, Long> {

    @Modifying
    @Query(value = "DELETE FROM ORGANIZATORZY WHERE WYDARZENIA_ID_WYDARZENIA = :wydarzenieId", nativeQuery = true)
    void deleteByWydarzenieId(@Param("wydarzenieId") Long wydarzenieId);
}