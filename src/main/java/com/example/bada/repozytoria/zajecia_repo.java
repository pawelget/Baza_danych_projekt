package com.example.bada.repozytoria;

import com.example.bada.baza.Zajecia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface zajecia_repo extends JpaRepository<Zajecia, Long> {

    @Query("SELECT z FROM Zajecia z LEFT JOIN z.organizacjaZajec o ORDER BY o.godzinaRozpoczecia ASC NULLS LAST")
    List<Zajecia> findAllOrderByData();
}