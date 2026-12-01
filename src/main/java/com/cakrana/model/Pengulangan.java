package com.cakrana.model;

import java.time.temporal.ChronoUnit;

/** Pola pengulangan pengingat. */
public enum Pengulangan {
    SEKALI(null),
    HARIAN(ChronoUnit.DAYS),
    MINGGUAN(ChronoUnit.WEEKS),
    BULANAN(ChronoUnit.MONTHS);

    private final ChronoUnit satuan;

    Pengulangan(ChronoUnit satuan) { this.satuan = satuan; }

    public ChronoUnit getSatuan() { return satuan; }

    public static Pengulangan dari(String teks) {
        try {
            return valueOf(teks.trim().toUpperCase());
        } catch (RuntimeException e) {
            return SEKALI;
        }
    }
}
