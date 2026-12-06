package com.cakrana.model;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class PengingatBeberapaKali implements AturanPengingat {
    private final List<Duration> daftarDurasi;

    public PengingatBeberapaKali(List<Duration> daftarDurasi) {
        if (daftarDurasi == null || daftarDurasi.isEmpty()) {
            throw new IllegalArgumentException("Daftar waktu pengingat tidak boleh kosong.");
        }
        for (Duration d : daftarDurasi) {
            if (d == null || d.isZero() || d.isNegative()) {
                throw new IllegalArgumentException("Setiap jeda pengingat harus lebih dari 0.");
            }
        }
        // Hilangkan duplikat dan urutkan dari jeda terbesar (paling awal berbunyi) ke terkecil
        this.daftarDurasi = daftarDurasi.stream()
                .distinct()
                .sorted(Comparator.reverseOrder())
                .toList();
    }

    // Pola bawaan sesuai contoh dokumen: 3 hari, 1 hari, dan 1 jam sebelum deadline
    public static PengingatBeberapaKali bawaan() {
        return new PengingatBeberapaKali(List.of(
                Duration.ofDays(3),
                Duration.ofDays(1),
                Duration.ofHours(1)
        ));
    }

    public List<Duration> getDaftarDurasi() {
        return daftarDurasi;
    }

    @Override
    public List<LocalDateTime> hitungWaktuBunyi(LocalDateTime waktuAcuan, LocalTime jamPagiBawaan) {
        if (waktuAcuan == null) {
            return List.of();
        }
        return daftarDurasi.stream()
                .map(waktuAcuan::minus)
                .toList();
    }

    @Override
    public String jenisAturan() {
        return "BEBERAPA_KALI";
    }

    @Override
    public String deskripsi() {
        String gabungan = daftarDurasi.stream()
                .map(PengingatBeberapaKali::formatDurasi)
                .collect(Collectors.joining(", "));
        return gabungan + " sebelum deadline";
    }

    private static String formatDurasi(Duration durasi) {
        long menit = durasi.toMinutes();
        if (menit % 1440 == 0) {
            return (menit / 1440) + " hari";
        }
        if (menit % 60 == 0) {
            return (menit / 60) + " jam";
        }
        return menit + " menit";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PengingatBeberapaKali that)) return false;
        return Objects.equals(daftarDurasi, that.daftarDurasi);
    }

    @Override
    public int hashCode() {
        return Objects.hash(daftarDurasi);
    }
}