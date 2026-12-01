package com.cakrana.model;

import java.time.LocalDate;

/** Satu catatan uang masuk atau keluar. Pemilik: Anggota 3. */
public class Transaksi {
    public enum Jenis { MASUK, KELUAR }

    private final LocalDate tanggal;
    private final Jenis jenis;
    private final long nominal;
    private final String keterangan;

    public Transaksi(LocalDate tanggal, Jenis jenis, long nominal, String keterangan) {
        this.tanggal = tanggal;
        this.jenis = jenis;
        this.nominal = nominal;
        this.keterangan = keterangan == null ? "" : keterangan;
    }

    public LocalDate getTanggal() { return tanggal; }
    public Jenis getJenis() { return jenis; }
    public long getNominal() { return nominal; }
    public String getKeterangan() { return keterangan; }
}
