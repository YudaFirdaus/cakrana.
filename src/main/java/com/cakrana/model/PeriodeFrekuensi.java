package com.cakrana.model;

import java.time.LocalDate;
import java.util.Objects;

public class PeriodeFrekuensi {
    private final LocalDate tanggalMulai;
    private final Frekuensi frekuensi;

    public PeriodeFrekuensi(LocalDate tanggalMulai, Frekuensi frekuensi) {
        if (tanggalMulai == null) {
            throw new IllegalArgumentException("Tanggal mulai periode tidak boleh kosong.");
        }
        if (frekuensi == null) {
            throw new IllegalArgumentException("Frekuensi tidak boleh kosong.");
        }
        this.tanggalMulai = tanggalMulai;
        this.frekuensi = frekuensi;
    }

    public LocalDate getTanggalMulai() {
        return tanggalMulai;
    }

    public Frekuensi getFrekuensi() {
        return frekuensi;
    }

    // Mengecek apakah periode ini sudah aktif pada tanggal yang dicek
    public boolean berlakuPada(LocalDate tanggal) {
        return tanggal != null && !tanggal.isBefore(tanggalMulai);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PeriodeFrekuensi that)) return false;
        return Objects.equals(tanggalMulai, that.tanggalMulai)
                && Objects.equals(frekuensi, that.frekuensi);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tanggalMulai, frekuensi);
    }

    @Override
    public String toString() {
        return tanggalMulai + " -> " + frekuensi.deskripsi();
    }
}