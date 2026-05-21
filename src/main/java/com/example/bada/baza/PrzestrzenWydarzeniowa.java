package com.example.bada.baza;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "PRZESTRZEN_WYDARZENIOWA")
public class PrzestrzenWydarzeniowa {
    @Id
    @Column(name = "ID_WYKORZYSTYWANEJ_SALI", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.RESTRICT)
    @JoinColumn(name = "WYDARZENIA_ID_WYDARZENIA", nullable = false)
    private Wydarzenia wydarzeniaIdWydarzenia;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.RESTRICT)
    @JoinColumn(name = "SALE_ID_SALI", nullable = false)
    private Sale saleIdSali;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Wydarzenia getWydarzeniaIdWydarzenia() {
        return wydarzeniaIdWydarzenia;
    }

    public void setWydarzeniaIdWydarzenia(Wydarzenia wydarzeniaIdWydarzenia) {
        this.wydarzeniaIdWydarzenia = wydarzeniaIdWydarzenia;
    }

    public Sale getSaleIdSali() {
        return saleIdSali;
    }

    public void setSaleIdSali(Sale saleIdSali) {
        this.saleIdSali = saleIdSali;
    }

}