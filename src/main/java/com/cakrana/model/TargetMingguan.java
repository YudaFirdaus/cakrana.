package com.cakrana.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.Objects;
import java.util.Set;

public class TargetMingguan implements Frekuensi {
    private final int targetPerMinggu;

    public TargetMingguan(int targetPerMinggu) {
        if (targetPerMinggu < 1 || targetPerMinggu > 6) {
            throw new IllegalArgumentException("Target mingguan harus antara 1 sampai 6 kali.");
        }
        this.targetPerMinggu = targetPerMinggu;
    }

    public int getTargetPerMinggu() {
        return targetPerMinggu;
    }

    @Override
    public boolean isWajibPada(LocalDate tanggal) {
        // Tidak dihitung sebagai kewajiban harian di kurva 7 hari
        return false;
    }

    @Override
    public boolean bolehDicentangPada(LocalDate tanggal) {
        // Semua hari dalam sepekan bebas dicentang
        return true;
    }

    @Override
    public boolean isBerbasisMingguan() {
        return true;
    }

    // Menghitung berapa kali dicentang pada pekan (Senin-Minggu) dari tanggal yang dicek
    public int hitungCapaianPekan(LocalDate tanggal, Set<LocalDate> tanggalSelesai) {
        if (tanggal == null || tanggalSelesai == null || tanggalSelesai.isEmpty()) {
            return 0;
        }
        LocalDate senin = tanggal.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate minggu = senin.plusDays(6);

        int jumlah = 0;
        for (LocalDate tgl : tanggalSelesai) {
            if (!tgl.isBefore(senin) && !tgl.isAfter(minggu)) {
                jumlah++;
            }
        }
        return jumlah;
    }

    @Override
    public boolean isTercapaiPada(LocalDate tanggal, Set<LocalDate> tanggalSelesai) {
        return hitungCapaianPekan(tanggal, tanggalSelesai) >= targetPerMinggu;
    }

    @Override
    public String deskripsi() {
        return targetPerMinggu + "x seminggu";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TargetMingguan that)) return false;
        return targetPerMinggu == that.targetPerMinggu;
    }

    @Override
    public int hashCode() {
        return Objects.hash(targetPerMinggu);
    }
}
