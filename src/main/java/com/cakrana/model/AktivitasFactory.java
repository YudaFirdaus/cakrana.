package com.cakrana.model;

import java.time.LocalDate;
import java.time.LocalTime;

/** Pola FACTORY: satu pintu untuk membuat Kebiasaan atau Tugas. Pemilik: Anggota 2. */
public final class AktivitasFactory {
    private AktivitasFactory() { }

    public static Aktivitas buat(String jenis, int id, String nama,
                                 LocalDate deadline, LocalTime jam, String keterangan) {
        switch (jenis.toLowerCase()) {
            case "kebiasaan": return new Kebiasaan(id, nama);
            case "tugas":     return new Tugas(id, nama, deadline, jam, keterangan);
            default: throw new IllegalArgumentException("Jenis tidak dikenal: " + jenis);
        }
    }
}
