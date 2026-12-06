package com.cakrana.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class Jadwal extends Aktivitas implements ItemAgenda {
    private LocalDate tanggal;
    private boolean seharian;
    private LocalTime jam;
    private String keterangan;
    private boolean tahunan;

    // Konstruktor untuk membuat jadwal baru
    public Jadwal(String nama, LocalDate tanggal, boolean seharian, LocalTime jam,
                  String keterangan, boolean tahunan) {
        super(nama);
        setTanggal(tanggal);
        setWaktu(seharian, jam);
        setKeterangan(keterangan);
        this.tahunan = tahunan;
    }

    // Konstruktor untuk memuat data lama dari file CSV
    public Jadwal(String id, String nama, LocalDate tanggal, boolean seharian, LocalTime jam,
                  String keterangan, boolean tahunan) {
        super(id, nama);
        setTanggal(tanggal);
        setWaktu(seharian, jam);
        setKeterangan(keterangan);
        this.tahunan = tahunan;
    }

    @Override
    public String jenis() {
        return "JADWAL";
    }

    @Override
    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal jadwal tidak boleh kosong.");
        }
        this.tanggal = tanggal;
    }

    @Override
    public boolean isSeharian() {
        return seharian;
    }

    @Override
    public LocalTime getJam() {
        return jam;
    }

    // Mengatur mode seharian atau jam mulai secara konsisten
    public void setWaktu(boolean seharian, LocalTime jam) {
        if (!seharian && jam == null) {
            throw new IllegalArgumentException("Jam mulai wajib diisi jika jadwal bukan seharian.");
        }
        this.seharian = seharian;
        this.jam = seharian ? null : jam;
    }

    @Override
    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        if (keterangan == null) {
            this.keterangan = "";
        } else {
            this.keterangan = keterangan.replace(";", ",").trim();
        }
    }

    public boolean isTahunan() {
        return tahunan;
    }

    public void setTahunan(boolean tahunan) {
        this.tahunan = tahunan;
    }

    @Override
    public boolean isTampilPada(LocalDate tanggalKalender) {
        if (tanggalKalender == null) {
            return false;
        }
        if (!tahunan) {
            return tanggal.equals(tanggalKalender);
        }
        // Jika tahunan, tampil setiap tahun pada bulan dan tanggal yang sama sejak tanggal mulai
        return !tanggalKalender.isBefore(tanggal)
                && tanggalKalender.getMonth() == tanggal.getMonth()
                && tanggalKalender.getDayOfMonth() == tanggal.getDayOfMonth();
    }

    // Menghitung tanggal kemunculan terdekat dari acuan (berguna untuk urut daftar Mendatang)
    public LocalDate getTanggalTerdekat(LocalDate acuan) {
        if (!tahunan || acuan == null || !acuan.isAfter(tanggal)) {
            return tanggal;
        }
        LocalDate kandidat = tanggal.withYear(acuan.getYear());
        if (kandidat.isBefore(acuan)) {
            kandidat = tanggal.withYear(acuan.getYear() + 1);
        }
        return kandidat;
    }

    @Override
    public boolean isTerlambat(LocalDateTime sekarang) {
        // Jadwal tidak memiliki status selesai maupun status terlambat
        return false;
    }

    @Override
    public PenandaKalender getJenisPenanda(LocalDateTime sekarang) {
        return PenandaKalender.CINCIN;
    }
}
