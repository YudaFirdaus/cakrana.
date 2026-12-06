package com.cakrana.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class Tugas extends Aktivitas implements ItemAgenda {
    public static final LocalTime JAM_BAWAAN = LocalTime.of(23, 59);

    private LocalDate tanggal;
    private LocalTime jam;
    private String keterangan;
    private boolean selesai;

    // Konstruktor untuk membuat tugas baru
    public Tugas(String nama, LocalDate tanggal, LocalTime jam, String keterangan) {
        super(nama);
        setTanggal(tanggal);
        setJam(jam);
        setKeterangan(keterangan);
        this.selesai = false;
    }

    // Konstruktor untuk memuat data lama dari file CSV
    public Tugas(String id, String nama, LocalDate tanggal, LocalTime jam,
                 String keterangan, boolean selesai) {
        super(id, nama);
        setTanggal(tanggal);
        setJam(jam);
        setKeterangan(keterangan);
        this.selesai = selesai;
    }

    @Override
    public String jenis() {
        return "TUGAS";
    }

    @Override
    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal deadline tugas tidak boleh kosong.");
        }
        this.tanggal = tanggal;
    }

    @Override
    public LocalTime getJam() {
        return jam;
    }

    public void setJam(LocalTime jam) {
        this.jam = (jam != null) ? jam : JAM_BAWAAN;
    }

    @Override
    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        if (keterangan == null) {
            this.keterangan = "";
        } else {
            // Mengganti titik koma dengan koma agar aman saat disimpan ke CSV
            this.keterangan = keterangan.replace(";", ",").trim();
        }
    }

    public boolean isSelesai() {
        return selesai;
    }

    public void setSelesai(boolean selesai) {
        this.selesai = selesai;
    }

    public LocalDateTime getDeadline() {
        return LocalDateTime.of(tanggal, jam);
    }

    @Override
    public boolean isSeharian() {
        return false;
    }

    @Override
    public boolean isTampilPada(LocalDate tanggalKalender) {
        return tanggal.equals(tanggalKalender);
    }

    @Override
    public boolean isTerlambat(LocalDateTime sekarang) {
        return !selesai && sekarang != null && sekarang.isAfter(getDeadline());
    }

    @Override
    public PenandaKalender getJenisPenanda(LocalDateTime sekarang) {
        return isTerlambat(sekarang) ? PenandaKalender.TITIK_TERLAMBAT : PenandaKalender.TITIK_TERISI;
    }
}
