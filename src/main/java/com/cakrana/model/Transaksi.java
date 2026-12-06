package com.cakrana.model;

import com.cakrana.exception.DataTidakValidException;

import java.time.LocalDate;

/** Satu catatan uang masuk/keluar. Dibuat sekali, tidak diubah lagi (immutable). */
public class Transaksi {

    private final int id;
    private final LocalDate tanggal;
    private final JenisTransaksi jenis;
    private final long jumlah;       // selalu positif, arah ditentukan oleh jenis
    private final String keterangan;
    private final int idWishlist;    // 0 bila tidak terkait wishlist (BELI dan BATAL_BELI mengisinya)

    public Transaksi(int id, LocalDate tanggal, JenisTransaksi jenis, long jumlah,
                     String keterangan, int idWishlist) {
        if (tanggal == null || jenis == null) {
            throw new DataTidakValidException("Tanggal dan jenis transaksi wajib diisi.");
        }
        if (jumlah <= 0) {
            throw new DataTidakValidException("Jumlah transaksi harus lebih dari 0.");
        }
        this.id = id;
        this.tanggal = tanggal;
        this.jenis = jenis;
        this.jumlah = jumlah;
        this.keterangan = keterangan == null ? "" : keterangan;
        this.idWishlist = idWishlist;
    }

    public int getId() { return id; }
    public LocalDate getTanggal() { return tanggal; }
    public JenisTransaksi getJenis() { return jenis; }
    public long getJumlah() { return jumlah; }
    public String getKeterangan() { return keterangan; }
    public int getIdWishlist() { return idWishlist; }

    /** Pengaruh ke saldo: positif untuk SETOR/BATAL_BELI, negatif untuk TARIK/BELI. */
    public long pengaruhSaldo() {
        return jenis.menambahSaldo() ? jumlah : -jumlah;
    }
}
