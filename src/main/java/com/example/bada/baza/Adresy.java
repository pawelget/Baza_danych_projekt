package com.example.bada.baza;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "ADRESY")
public class Adresy {
    @Id
    @Column(name = "ID_ADRESU", nullable = false)
    private Long id;

    @Column(name = "MIASTO", nullable = false, length = 30)
    private String miasto;

    @Column(name = "ULICA", nullable = false, length = 30)
    private String ulica;

    @Column(name = "NUMER_DOMU", nullable = false, length = 5)
    private String numerDomu;

    @Column(name = "NUMER_MIESZKANIA")
    private Long numerMieszkania;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.RESTRICT)
    @JoinColumn(name = "POCZTY_ID_POCZTY", nullable = false)
    private Poczty pocztyIdPoczty;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMiasto() {
        return miasto;
    }

    public void setMiasto(String miasto) {
        this.miasto = miasto;
    }

    public String getUlica() {
        return ulica;
    }

    public void setUlica(String ulica) {
        this.ulica = ulica;
    }

    public String getNumerDomu() {
        return numerDomu;
    }

    public void setNumerDomu(String numerDomu) {
        this.numerDomu = numerDomu;
    }

    public Long getNumerMieszkania() {
        return numerMieszkania;
    }

    public void setNumerMieszkania(Long numerMieszkania) {
        this.numerMieszkania = numerMieszkania;
    }

    public Poczty getPocztyIdPoczty() {
        return pocztyIdPoczty;
    }

    public void setPocztyIdPoczty(Poczty pocztyIdPoczty) {
        this.pocztyIdPoczty = pocztyIdPoczty;
    }

}