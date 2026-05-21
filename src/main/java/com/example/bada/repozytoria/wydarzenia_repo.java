package com.example.bada.repozytoria;

import com.example.bada.baza.Wydarzenia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface wydarzenia_repo extends JpaRepository<Wydarzenia, Long> {
}