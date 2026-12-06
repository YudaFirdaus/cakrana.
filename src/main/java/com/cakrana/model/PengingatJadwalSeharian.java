package com.cakrana.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class PengingatJadwalSeharian implements AturanPengingat {
    public static final LocalTime JAM_PAGI_DEFAULT = LocalTime.of(7, 0);

    private final boolean hariH;
    private final boolean hMin1;

    public PengingatJadwalSeharian(boolean hariH, boolean hMin1) {
        if (!hariH && !hMin1) {
            throw new IllegalArgumentException("Pilih minimal Hari-H atau H-1 (atau gunakan TanpaPengingat).");
        }
        this.hariH = hariH;
        this.hMin1 = hMin1;
    }

    public boolean isHariH() {
        return hariH;
    }

    public boolean isHMin1() {
        return hMin1;
    }

    @Override
    public List<LocalDateTime> hitungWaktuBunyi(LocalDateTime waktuAcuan, LocalTime jamPagiBawaan) {
        if (waktuAcuan == null) {
            return List.of();
        }
        LocalDate tanggalAcara = waktuAcuan.toLocalDate();
        LocalTime jam = (jamPagiBawaan != null) ? jamPagiBawaan : JAM_PAGI_DEFAULT;

        List<LocalDateTime> hasil = new ArrayList<>();
        // H-1 dimasukkan lebih dulu agar urutan waktu kronologis
        if (hMin1) {
            hasil.add(LocalDateTime.of(tanggalAcara.minusDays(1), jam));
        }
        if (hariH) {
            hasil.add(LocalDateTime.of(tanggalAcara, jam));
        }
        return List.copyOf(hasil);
    }

    @Override
    public String jenisAturan() {
        return "JADWAL_SEHARIAN";
    }

    @Override
    public String deskripsi() {
        if (hariH && hMin1) {
            return "H-1 dan Hari-H pada jam pagi bawaan";
        }
        return hariH ? "Hari-H pada jam pagi bawaan" : "H-1 pada jam pagi bawaan";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PengingatJadwalSeharian that)) return false;
        return hariH == that.hariH && hMin1 == that.hMin1;
    }

    @Override
    public int hashCode() {
        return Objects.hash(hariH, hMin1);
    }
}
