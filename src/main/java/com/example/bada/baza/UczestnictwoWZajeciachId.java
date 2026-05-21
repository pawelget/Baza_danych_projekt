package com.example.bada.baza;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class UczestnictwoWZajeciachId implements Serializable {
    private static final long serialVersionUID = 8746692646379053486L;
    @Column(name = "KLIENCI_ID_KLIENTA", nullable = false)
    private Long klienciIdKlienta;

    @Column(name = "ZAJECIA_ID_ZAJEC", nullable = false)
    private Long zajeciaIdZajec;

    public Long getKlienciIdKlienta() {
        return klienciIdKlienta;
    }

    public void setKlienciIdKlienta(Long klienciIdKlienta) {
        this.klienciIdKlienta = klienciIdKlienta;
    }

    public Long getZajeciaIdZajec() {
        return zajeciaIdZajec;
    }

    public void setZajeciaIdZajec(Long zajeciaIdZajec) {
        this.zajeciaIdZajec = zajeciaIdZajec;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UczestnictwoWZajeciachId entity = (UczestnictwoWZajeciachId) o;
        return Objects.equals(this.klienciIdKlienta, entity.klienciIdKlienta) &&
                Objects.equals(this.zajeciaIdZajec, entity.zajeciaIdZajec);
    }

    @Override
    public int hashCode() {
        return Objects.hash(klienciIdKlienta, zajeciaIdZajec);
    }
}