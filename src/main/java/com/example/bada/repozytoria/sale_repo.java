package com.example.bada.repozytoria;

import com.example.bada.baza.Sale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface sale_repo extends JpaRepository<Sale, Long> {
}