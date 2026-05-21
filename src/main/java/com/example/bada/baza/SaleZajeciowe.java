package com.example.bada.baza;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "SALE_ZAJECIOWE")
public class SaleZajeciowe {
    @Id
    @Column(name = "ID_WYKORZYSTYWANEJ_SALI", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.RESTRICT)
    @JoinColumn(name = "SALE_ID_SALI", nullable = false)
    private Sale saleIdSali;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.RESTRICT)
    @JoinColumn(name = "ZAJECIA_ID_ZAJEC", nullable = false)
    private Zajecia zajeciaIdZajec;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Sale getSaleIdSali() {
        return saleIdSali;
    }

    public void setSaleIdSali(Sale saleIdSali) {
        this.saleIdSali = saleIdSali;
    }

    public Zajecia getZajeciaIdZajec() {
        return zajeciaIdZajec;
    }

    public void setZajeciaIdZajec(Zajecia zajeciaIdZajec) {
        this.zajeciaIdZajec = zajeciaIdZajec;
    }

}