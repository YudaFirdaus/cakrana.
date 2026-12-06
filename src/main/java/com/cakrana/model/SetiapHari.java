package com.cakrana.model;

import java.time.LocalDate;
import java.util.Set;

public class SetiapHari implements Frekuensi {

    @Override
    public boolean isWajibPada(LocalDate tanggal) {
        return true;
    }

    @Override
    public boolean bolehDicentangPada(LocalDate tanggal) {
        return true;
    }

    @Override
    public boolean isBerbasisMingguan() {
        return false;
    }

    @Override
    public boolean isTercapaiPada(LocalDate tanggal, Set<LocalDate> tanggalSelesai) {
        return tanggalSelesai != null && tanggalSelesai.contains(tanggal);
    }

    @Override
    public String deskripsi() {
        return "Setiap hari";
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o != null && getClass() == o.getClass());
    }

    @Override
    public int hashCode() {
        return SetiapHari.class.hashCode();
    }
}
