package com.cakrana.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public interface ItemAgenda {

    enum PenandaKalender {
        TITIK_TERISI,
        TITIK_TERLAMBAT,
        CINCIN
    }

    String getId();

    String getNama();

    LocalDate getTanggal();

    // Mengembalikan null jika jadwal bersifat seharian
    LocalTime getJam();

    String getKeterangan();

    boolean isSeharian();

    // Mengecek apakah item tampil pada tanggal kalender tertentu (mendukung jadwal tahunan)
    boolean isTampilPada(LocalDate tanggal);

    // Mengecek apakah item sudah melewati batas waktu acuan
    boolean isTerlambat(LocalDateTime sekarang);

    // Menentukan penanda titik atau cincin pada kalender
    PenandaKalender getJenisPenanda(LocalDateTime sekarang);
}
