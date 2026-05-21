package com.example.bada.repozytoria;

import com.example.bada.baza.SaleZajeciowe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface sale_zajeciowe_repo extends JpaRepository<SaleZajeciowe, Long> {
    void deleteByZajeciaIdZajec_Id(Long zajeciaId);
}
