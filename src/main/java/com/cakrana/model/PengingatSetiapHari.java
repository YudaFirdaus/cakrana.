package com.cakrana.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class PengingatSetiapHari implements AturanPengingat {
    private final LocalDate tanggalMulai;
    private final LocalTime jamPilihan;

    public PengingatSetiapHari(LocalDate tanggalMulai, LocalTime jamPilihan) {
        if (tanggalMulai == null) {
            throw new IllegalArgumentException("Tanggal mulai pengingat tidak boleh kosong.");
        }
        if (jamPilihan == null) {
            throw new IllegalArgumentException("Jam pilihan pengingat tidak boleh kosong.");
        }
        this.tanggalMulai = tanggalMulai;
        this.jamPilihan = jamPilihan;
    }

    public LocalDate getTanggalMulai() {
        return tanggalMulai;
    }

    public LocalTime getJamPilihan() {
        return jamPilihan;
    }

    @Override
    public List<LocalDateTime> hitungWaktuBunyi(LocalDateTime waktuAcuan, LocalTime jamPagiBawaan) {
        if (waktuAcuan == null) {
            return List.of();
        }
        LocalDate tanggalDeadline = waktuAcuan.toLocalDate();
        if (tanggalMulai.isAfter(tanggalDeadline)) {
            return List.of();
        }

        List<LocalDateTime> hasil = new ArrayList<>();
        for (LocalDate tgl = tanggalMulai; !tgl.isAfter(tanggalDeadline); tgl = tgl.plusDays(1)) {
            LocalDateTime kandidat = LocalDateTime.of(tgl, jamPilihan);
            // Berhenti bila melewati waktu deadline pada hari terakhir
            if (!kandidat.isAfter(waktuAcuan)) {
                hasil.add(kandidat);
            }
        }
        return List.copyOf(hasil);
    }

    @Override
    public String jenisAturan() {
        return "SETIAP_HARI";
    }

    @Override
    public String deskripsi() {
        return "Setiap hari pukul " + jamPilihan + " sampai deadline";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PengingatSetiapHari that)) return false;
        return Objects.equals(tanggalMulai, that.tanggalMulai)
                && Objects.equals(jamPilihan, that.jamPilihan);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tanggalMulai, jamPilihan);
    }
}
