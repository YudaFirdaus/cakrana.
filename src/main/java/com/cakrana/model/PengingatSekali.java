package com.cakrana.model;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;

public class PengingatSekali implements AturanPengingat {

    public enum Satuan {
        MENIT,
        HARI
    }

    private final int jumlah;
    private final Satuan satuan;

    public PengingatSekali(int jumlah, Satuan satuan) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah waktu pengingat harus lebih dari 0.");
        }
        if (satuan == null) {
            throw new IllegalArgumentException("Satuan waktu tidak boleh kosong.");
        }
        this.jumlah = jumlah;
        this.satuan = satuan;
    }

    public int getJumlah() {
        return jumlah;
    }

    public Satuan getSatuan() {
        return satuan;
    }

    @Override
    public List<LocalDateTime> hitungWaktuBunyi(LocalDateTime waktuAcuan, LocalTime jamPagiBawaan) {
        if (waktuAcuan == null) {
            return List.of();
        }
        LocalDateTime waktuBunyi = switch (satuan) {
            case MENIT -> waktuAcuan.minusMinutes(jumlah);
            case HARI -> waktuAcuan.minusDays(jumlah);
        };
        return List.of(waktuBunyi);
    }

    @Override
    public String jenisAturan() {
        return "SEKALI";
    }

    @Override
    public String deskripsi() {
        String teksSatuan = (satuan == Satuan.MENIT) ? "menit" : "hari";
        return jumlah + " " + teksSatuan + " sebelum deadline";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PengingatSekali that)) return false;
        return jumlah == that.jumlah && satuan == that.satuan;
    }

    @Override
    public int hashCode() {
        return Objects.hash(jumlah, satuan);
    }
}
