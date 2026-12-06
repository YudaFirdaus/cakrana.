package com.cakrana.model;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public interface AturanPengingat {

    // Menghitung daftar jadwal waktu bunyi berdasarkan waktu acuan (deadline tugas / waktu jadwal)
    List<LocalDateTime> hitungWaktuBunyi(LocalDateTime waktuAcuan, LocalTime jamPagiBawaan);

    // Nama kode pola untuk identifikasi dan penyimpanan CSV
    String jenisAturan();

    // Teks ringkas yang tampil di pilihan form UI
    String deskripsi();
}
