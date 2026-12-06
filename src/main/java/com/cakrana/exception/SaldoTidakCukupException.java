package com.cakrana.exception;

import com.cakrana.core.Rupiah;

/** Dilempar bila uang yang "Tersedia" tidak cukup (tarik, centang kotak, beli, hapus transaksi). */
public class SaldoTidakCukupException extends RuntimeException {

    private final long tersedia;
    private final long dibutuhkan;

    public SaldoTidakCukupException(long tersedia, long dibutuhkan) {
        super("Saldo tersedia tidak cukup. Tersedia " + Rupiah.format(tersedia)
                + ", dibutuhkan " + Rupiah.format(dibutuhkan) + ".");
        this.tersedia = tersedia;
        this.dibutuhkan = dibutuhkan;
    }

    /** Untuk pesan khusus, misalnya saat menghapus transaksi. */
    public SaldoTidakCukupException(String pesan) {
        super(pesan);
        this.tersedia = 0;
        this.dibutuhkan = 0;
    }

    public long getTersedia() { return tersedia; }
    public long getDibutuhkan() { return dibutuhkan; }
}
