package com.cakrana.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public class HariTertentu implements Frekuensi {
    private final Set<DayOfWeek> hariTerjadwal;

    public HariTertentu(Set<DayOfWeek> hariTerjadwal) {
        if (hariTerjadwal == null || hariTerjadwal.isEmpty()) {
            throw new IllegalArgumentException("Pilih minimal 1 hari untuk frekuensi hari tertentu.");
        }
        // EnumSet otomatis mengurutkan hari dari MONDAY sampai SUNDAY tanpa duplikat
        this.hariTerjadwal = Collections.unmodifiableSet(EnumSet.copyOf(hariTerjadwal));
    }

    public Set<DayOfWeek> getHariTerjadwal() {
        return hariTerjadwal;
    }

    @Override
    public boolean isWajibPada(LocalDate tanggal) {
        return tanggal != null && hariTerjadwal.contains(tanggal.getDayOfWeek());
    }

    @Override
    public boolean bolehDicentangPada(LocalDate tanggal) {
        // Hanya hari terjadwal yang boleh dicentang, hari lain terkunci (-)
        return isWajibPada(tanggal);
    }

    @Override
    public boolean isBerbasisMingguan() {
        return false;
    }

    @Override
    public boolean isTercapaiPada(LocalDate tanggal, Set<LocalDate> tanggalSelesai) {
        return isWajibPada(tanggal)
                && tanggalSelesai != null
                && tanggalSelesai.contains(tanggal);
    }

    @Override
    public String deskripsi() {
        String daftarHari = hariTerjadwal.stream()
                .map(HariTertentu::namaHariIndonesia)
                .collect(Collectors.joining(", "));
        return "Hari tertentu (" + daftarHari + ")";
    }

    private static String namaHariIndonesia(DayOfWeek hari) {
        return switch (hari) {
            case MONDAY -> "Senin";
            case TUESDAY -> "Selasa";
            case WEDNESDAY -> "Rabu";
            case THURSDAY -> "Kamis";
            case FRIDAY -> "Jumat";
            case SATURDAY -> "Sabtu";
            case SUNDAY -> "Minggu";
        };
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof HariTertentu that)) return false;
        return Objects.equals(hariTerjadwal, that.hariTerjadwal);
    }

    @Override
    public int hashCode() {
        return Objects.hash(hariTerjadwal);
    }
}
