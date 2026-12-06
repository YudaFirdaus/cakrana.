package com.cakrana.model;

/** Empat jenis transaksi tabungan (bagian 4.3). */
public enum JenisTransaksi {
    SETOR(true),        // uang masuk
    TARIK(false),       // uang keluar
    BELI(false),        // beli wishlist dari tabungan
    BATAL_BELI(true);   // pembelian dibatalkan, uang kembali

    private final boolean menambahSaldo;

    JenisTransaksi(boolean menambahSaldo) {
        this.menambahSaldo = menambahSaldo;
    }

    public boolean menambahSaldo() { return menambahSaldo; }
}
