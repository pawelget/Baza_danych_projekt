package com.example.bada.repozytoria;

import com.example.bada.baza.OrganizacjaZajec;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface organizacja_zajec_repo extends JpaRepository<OrganizacjaZajec, Long> {
    void deleteByZajeciaIdZajec_Id(Long zajeciaId);


}
