package com.cakrana.model;

import java.time.LocalDate;
import java.time.LocalTime;

public final class AktivitasFactory {

    // Mencegah instansiasi karena semua method pembuat objek bersifat static
    private AktivitasFactory() {
    }

    public static Kebiasaan buatKebiasaan(String nama, Frekuensi frekuensiAwal, LocalDate tanggalMulai) {
        return new Kebiasaan(nama, frekuensiAwal, tanggalMulai);
    }

    public static Tugas buatTugas(String nama, LocalDate tanggal, LocalTime jam, String keterangan) {
        return new Tugas(nama, tanggal, jam, keterangan);
    }

    public static Jadwal buatJadwalSeharian(String nama, LocalDate tanggal, String keterangan, boolean tahunan) {
        return new Jadwal(nama, tanggal, true, null, keterangan, tahunan);
    }

    public static Jadwal buatJadwalDenganJam(String nama, LocalDate tanggal, LocalTime jam,
                                             String keterangan, boolean tahunan) {
        return new Jadwal(nama, tanggal, false, jam, keterangan, tahunan);
    }

    public static Jadwal buatJadwal(String nama, LocalDate tanggal, boolean seharian,
                                    LocalTime jam, String keterangan, boolean tahunan) {
        return new Jadwal(nama, tanggal, seharian, jam, keterangan, tahunan);
    }
}