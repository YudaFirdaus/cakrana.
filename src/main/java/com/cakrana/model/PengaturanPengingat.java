package com.cakrana.model;

import com.cakrana.exception.DataTidakValidException;

import java.time.LocalTime;
import java.util.List;

/** Pilihan pengguna tentang pengingat (bagian 4.4): aktif, bunyi, jam pagi bawaan, pola bawaan tugas baru. */
public class PengaturanPengingat {

    public static final String TANPA = "TANPA";
    public static final String SEKALI = "SEKALI";
    public static final String BEBERAPA = "BEBERAPA";
    public static final String SETIAP_HARI = "SETIAP_HARI";
    public static final List<String> POLA_TUGAS = List.of(TANPA, SEKALI, BEBERAPA, SETIAP_HARI);

    private boolean aktif = true;
    private boolean bunyi = true;
    private LocalTime jamPagiBawaan = LocalTime.of(7, 0);
    private String polaBawaanTugas = TANPA;

    public boolean isAktif() { return aktif; }
    public boolean isBunyi() { return bunyi; }
    public LocalTime getJamPagiBawaan() { return jamPagiBawaan; }
    public String getPolaBawaanTugas() { return polaBawaanTugas; }

    public void setAktif(boolean aktif) { this.aktif = aktif; }
    public void setBunyi(boolean bunyi) { this.bunyi = bunyi; }

    public void setJamPagiBawaan(LocalTime jam) {
        if (jam == null) throw new DataTidakValidException("Jam pagi bawaan wajib diisi.");
        this.jamPagiBawaan = jam;
    }

    public void setPolaBawaanTugas(String pola) {
        if (pola == null || !POLA_TUGAS.contains(pola)) {
            throw new DataTidakValidException("Pola pengingat tidak dikenal: " + pola + ". Pilihan: " + POLA_TUGAS);
        }
        this.polaBawaanTugas = pola;
    }
}
