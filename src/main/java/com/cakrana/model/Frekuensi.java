package com.cakrana.model;

import java.time.LocalDate;
import java.util.Set;

public interface Frekuensi {

    // True jika kebiasaan wajib pada tanggal ini (untuk hitung persen harian & jadwal pengingat)
    boolean isWajibPada(LocalDate tanggal);

    // True jika kotak centang pada tanggal ini boleh diklik di tabel mingguan
    boolean bolehDicentangPada(LocalDate tanggal);

    // True khusus untuk TargetMingguan (tidak ikut kurva harian, dihitung per pekan)
    boolean isBerbasisMingguan();

    // Mengecek apakah target pada tanggal (atau pekan dari tanggal itu) sudah terpenuhi
    boolean isTercapaiPada(LocalDate tanggal, Set<LocalDate> tanggalSelesai);

    // Teks ringkas untuk tampilan UI atau penyimpanan CSV (misal: "Setiap hari", "3x seminggu")
    String deskripsi();
}
