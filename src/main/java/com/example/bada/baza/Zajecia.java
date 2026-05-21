package com.example.bada.baza;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.List;

@Entity
@Table(name = "ZAJECIA")
public class Zajecia {
    @Id
    @Column(name = "ID_ZAJEC", nullable = false)
    private Long id;

    @Column(name = "TEMAT", length = 20)
    private String temat;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.RESTRICT)
    @JoinColumn(name = "PLACOWKI_ID_PLACOWKI", nullable = false)
    private Placowki placowkiIdPlacowki;

    @OneToMany(mappedBy = "zajeciaIdZajec", fetch = FetchType.LAZY)
    private List<OrganizacjaZajec> organizacjaZajec;

    @OneToMany(mappedBy = "zajeciaIdZajec", fetch = FetchType.LAZY)
    private List<SaleZajeciowe> saleZajeciowe;

    // Gettery i settery
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTemat() {
        return temat;
    }

    public void setTemat(String temat) {
        this.temat = temat;
    }

    public Placowki getPlacowkiIdPlacowki() {
        return placowkiIdPlacowki;
    }

    public void setPlacowkiIdPlacowki(Placowki placowkiIdPlacowki) {
        this.placowkiIdPlacowki = placowkiIdPlacowki;
    }

    public List<OrganizacjaZajec> getOrganizacjaZajec() {
        return organizacjaZajec;
    }

    public void setOrganizacjaZajec(List<OrganizacjaZajec> organizacjaZajec) {
        this.organizacjaZajec = organizacjaZajec;
    }

    public List<SaleZajeciowe> getSaleZajeciowe() {
        return saleZajeciowe;
    }

    public void setSaleZajeciowe(List<SaleZajeciowe> saleZajeciowe) {
        this.saleZajeciowe = saleZajeciowe;
    }
}