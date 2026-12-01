package com.cakrana.controller;

import com.cakrana.core.DataManager;
import com.cakrana.model.Wishlist;

import java.time.LocalDate;

/** Controller untuk Tabungan dan Wishlist. Dipanggil oleh View. Pemilik: Anggota 3. */
public class TabunganController {
    private final DataManager data = DataManager.getInstance();

    public void setor(long nominal, String keterangan) {
        data.getTabungan().masuk(nominal, keterangan);
        data.beritahu();
    }

    public void tarik(long nominal, String keterangan) {
        data.getTabungan().keluar(nominal, keterangan);
        data.beritahu();
    }

    public void tambahWishlist(String nama, long harga, long nominalKotak) {
        if (nama == null || nama.isBlank()) throw new IllegalArgumentException("Nama wajib diisi");
        data.getTabungan().tambahWishlist(new Wishlist(data.idBaru(), nama, harga, nominalKotak));
        data.beritahu();
    }

    public void isiKotak(int idWishlist, int jumlah) {
        Wishlist w = data.getTabungan().cariWishlist(idWishlist);
        if (w != null) {
            w.isiKotak(jumlah);
            data.beritahu();
        }
    }

    public void beli(int idWishlist, boolean dariTabungan, LocalDate tanggal) {
        Wishlist w = data.getTabungan().cariWishlist(idWishlist);
        if (w != null) {
            data.getTabungan().beli(w, dariTabungan, tanggal);
            data.beritahu();
        }
    }
}
