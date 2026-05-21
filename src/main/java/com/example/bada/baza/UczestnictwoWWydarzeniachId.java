package com.example.bada.baza;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class UczestnictwoWWydarzeniachId implements Serializable {
    private static final long serialVersionUID = -3050670239809189152L;
    @Column(name = "WYDARZENIA_ID_WYDARZENIA", nullable = false)
    private Long wydarzeniaIdWydarzenia;

    @Column(name = "KLIENCI_ID_KLIENTA", nullable = false)
    private Long klienciIdKlienta;

    public Long getWydarzeniaIdWydarzenia() {
        return wydarzeniaIdWydarzenia;
    }

    public void setWydarzeniaIdWydarzenia(Long wydarzeniaIdWydarzenia) {
        this.wydarzeniaIdWydarzenia = wydarzeniaIdWydarzenia;
    }

    public Long getKlienciIdKlienta() {
        return klienciIdKlienta;
    }

    public void setKlienciIdKlienta(Long klienciIdKlienta) {
        this.klienciIdKlienta = klienciIdKlienta;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UczestnictwoWWydarzeniachId entity = (UczestnictwoWWydarzeniachId) o;
        return Objects.equals(this.wydarzeniaIdWydarzenia, entity.wydarzeniaIdWydarzenia) &&
                Objects.equals(this.klienciIdKlienta, entity.klienciIdKlienta);
    }

    @Override
    public int hashCode() {
        return Objects.hash(wydarzeniaIdWydarzenia, klienciIdKlienta);
    }
}