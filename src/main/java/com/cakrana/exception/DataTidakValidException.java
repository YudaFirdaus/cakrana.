package com.cakrana.exception;

/** Dilempar bila data salah: isian tidak valid, atau baris CSV rusak (lengkap dengan nomor barisnya). */
public class DataTidakValidException extends RuntimeException {

    private final int nomorBaris; // 0 = bukan masalah baris file

    public DataTidakValidException(String pesan) {
        super(pesan);
        this.nomorBaris = 0;
    }

    public DataTidakValidException(String pesan, int nomorBaris) {
        super("Baris " + nomorBaris + ": " + pesan);
        this.nomorBaris = nomorBaris;
    }

    public DataTidakValidException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
        this.nomorBaris = 0;
    }

    public int getNomorBaris() { return nomorBaris; }
}
