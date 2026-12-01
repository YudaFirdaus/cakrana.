package com.cakrana.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Memiliki (composition) daftar Transaksi dan Wishlist. Pemilik: Anggota 3. */
public class Tabungan {
    private long saldo;
    private final List<Transaksi> riwayat = new ArrayList<>();
    private final List<Wishlist> wishlist = new ArrayList<>();

    public long getSaldo() { return saldo; }
    public List<Transaksi> getRiwayat() { return Collections.unmodifiableList(riwayat); }
    public List<Wishlist> getWishlist() { return Collections.unmodifiableList(wishlist); }

    public void masuk(long nominal, String keterangan) {
        cekNominal(nominal);
        catat(Transaksi.Jenis.MASUK, nominal, keterangan, LocalDate.now());
    }

    public void keluar(long nominal, String keterangan) {
        cekNominal(nominal);
        catat(Transaksi.Jenis.KELUAR, nominal, keterangan, LocalDate.now());
    }

    public void tambahWishlist(Wishlist w) { wishlist.add(w); }

    public Wishlist cariWishlist(int id) {
        for (Wishlist w : wishlist) {
            if (w.getId() == id) return w;
        }
        return null;
    }

    /** Menandai wishlist tercapai; bila dariTabungan, saldo berkurang sebesar harga. */
    public void beli(Wishlist w, boolean dariTabungan, LocalDate tanggal) {
        if (dariTabungan) {
            cekNominal(w.getHarga());
            catat(Transaksi.Jenis.KELUAR, w.getHarga(), "Beli: " + w.getNama(), tanggal);
        }
        w.tandaiTercapai(tanggal);
    }

    private void cekNominal(long nominal) {
        if (nominal <= 0) throw new IllegalArgumentException("Nominal harus lebih dari 0");
    }

    private void catat(Transaksi.Jenis jenis, long nominal, String keterangan, LocalDate tanggal) {
        if (jenis == Transaksi.Jenis.KELUAR && nominal > saldo) {
            throw new IllegalArgumentException("Saldo tidak cukup");
        }
        saldo += (jenis == Transaksi.Jenis.MASUK) ? nominal : -nominal;
        riwayat.add(new Transaksi(tanggal, jenis, nominal, keterangan));
    }
}
