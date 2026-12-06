package com.cakrana.model;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class PengingatJadwalDenganJam implements AturanPengingat {

    public enum SebelumAcara {
        TIDAK_ADA,
        MENIT_30,
        JAM_1
    }

    private final SebelumAcara sebelumAcara;
    private final boolean hMin1;

    public PengingatJadwalDenganJam(SebelumAcara sebelumAcara, boolean hMin1) {
        SebelumAcara pilihan = (sebelumAcara != null) ? sebelumAcara : SebelumAcara.TIDAK_ADA;
        if (pilihan == SebelumAcara.TIDAK_ADA && !hMin1) {
            throw new IllegalArgumentException("Pilih minimal pengingat sebelum acara atau H-1 (atau gunakan TanpaPengingat).");
        }
        this.sebelumAcara = pilihan;
        this.hMin1 = hMin1;
    }

    public SebelumAcara getSebelumAcara() {
        return sebelumAcara;
    }

    public boolean isHMin1() {
        return hMin1;
    }

    @Override
    public List<LocalDateTime> hitungWaktuBunyi(LocalDateTime waktuAcuan, LocalTime jamPagiBawaan) {
        if (waktuAcuan == null) {
            return List.of();
        }
        LocalTime jamPagi = (jamPagiBawaan != null) ? jamPagiBawaan : PengingatJadwalSeharian.JAM_PAGI_DEFAULT;

        List<LocalDateTime> hasil = new ArrayList<>();
        // H-1 dimasukkan lebih dulu agar daftar tetap urut kronologis
        if (hMin1) {
            hasil.add(LocalDateTime.of(waktuAcuan.toLocalDate().minusDays(1), jamPagi));
        }
        if (sebelumAcara == SebelumAcara.MENIT_30) {
            hasil.add(waktuAcuan.minusMinutes(30));
        } else if (sebelumAcara == SebelumAcara.JAM_1) {
            hasil.add(waktuAcuan.minusHours(1));
        }
        return List.copyOf(hasil);
    }

    @Override
    public String jenisAturan() {
        return "JADWAL_DENGAN_JAM";
    }

    @Override
    public String deskripsi() {
        String teksSebelum = switch (sebelumAcara) {
            case TIDAK_ADA -> "";
            case MENIT_30 -> "30 menit sebelum";
            case JAM_1 -> "1 jam sebelum";
        };
        if (hMin1 && !teksSebelum.isEmpty()) {
            return "H-1 dan " + teksSebelum;
        }
        return hMin1 ? "H-1 pada jam pagi bawaan" : teksSebelum;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PengingatJadwalDenganJam that)) return false;
        return sebelumAcara == that.sebelumAcara && hMin1 == that.hMin1;
    }

    @Override
    public int hashCode() {
        return Objects.hash(sebelumAcara, hMin1);
    }
}