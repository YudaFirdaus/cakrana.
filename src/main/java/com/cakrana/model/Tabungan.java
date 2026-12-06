package com.cakrana.model;

import com.cakrana.core.Rupiah;
import com.cakrana.exception.DataTidakValidException;
import com.cakrana.exception.SaldoTidakCukupException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Tabungan {

    private final List<Transaksi> daftarTransaksi = new ArrayList<>();
    private final List<Wishlist> daftarWishlist = new ArrayList<>();

    public Tabungan() { }

    public Tabungan(List<Transaksi> transaksi, List<Wishlist> wishlist) {
        daftarTransaksi.addAll(transaksi);
        daftarWishlist.addAll(wishlist);
    }

    public long getSaldo() {
        long saldo = 0;
        for (Transaksi t : daftarTransaksi) saldo += t.pengaruhSaldo();
        return saldo;
    }

    public long getTeralokasi() {
        long total = 0;
        for (Wishlist w : daftarWishlist) {
            if (!w.isDibeli()) total += w.teralokasi();
        }
        return total;
    }

    public long getTersedia() { return getSaldo() - getTeralokasi(); }

    public List<Transaksi> getDaftarTransaksi() { return Collections.unmodifiableList(daftarTransaksi); }
    public List<Wishlist> getDaftarWishlist() { return Collections.unmodifiableList(daftarWishlist); }

    public Transaksi setor(LocalDate tanggal, long jumlah, String keterangan) {
        return catat(tanggal, JenisTransaksi.SETOR, jumlah, keterangan, 0);
    }

    public Transaksi tarik(LocalDate tanggal, long jumlah, String keterangan) {
        if (jumlah > getTersedia()) throw new SaldoTidakCukupException(getTersedia(), jumlah);
        return catat(tanggal, JenisTransaksi.TARIK, jumlah, keterangan, 0);
    }

    public Wishlist tambahWishlist(String nama, long harga, long nominalKotak) {
        Wishlist w = new Wishlist(idWishlistBerikut(), nama, harga, nominalKotak);
        daftarWishlist.add(w);
        return w;
    }

    public void ubahWishlist(int idWishlist, String nama, long harga) {
        Wishlist w = cariWishlistAktif(idWishlist);
        long tersediaLama = getTersedia();
        Wishlist cadangan = w.salinan();
        w.ubahNama(nama);
        w.ubahHarga(harga);
        if (getTersedia() < 0) {
            long tambahanAlokasi = tersediaLama - getTersedia();
            w.pulihkanDari(cadangan);
            throw new SaldoTidakCukupException(tersediaLama, tambahanAlokasi);
        }
    }

    public void ubahNominalKotak(int idWishlist, long nominalBaru) {
        cariWishlistAktif(idWishlist).ubahNominal(nominalBaru);
    }

    public void hapusWishlist(int idWishlist) {
        daftarWishlist.remove(cariWishlist(idWishlist));
    }

    public void centangKotak(int idWishlist, int indeks) {
        Wishlist w = cariWishlistAktif(idWishlist);
        if (w.isKotakTercentang(indeks)) return;
        long nilai = w.nilaiKotak(indeks);
        if (nilai > getTersedia()) throw new SaldoTidakCukupException(getTersedia(), nilai);
        w.centang(indeks);
    }

    public void lepasKotak(int idWishlist, int indeks) {
        cariWishlistAktif(idWishlist).lepas(indeks);
    }

    public Transaksi beliDariTabungan(int idWishlist, LocalDate tanggal) {
        Wishlist w = cariWishlistAktif(idWishlist);
        long bisaDipakai = getTersedia() + w.teralokasi();
        if (bisaDipakai < w.getHarga()) throw new SaldoTidakCukupException(bisaDipakai, w.getHarga());
        Transaksi t = catat(tanggal, JenisTransaksi.BELI, w.getHarga(), "Beli " + w.getNama(), w.getId());
        w.tandaiDibeli(tanggal, true);
        return t;
    }

    public void beliDariUangLain(int idWishlist, LocalDate tanggalBeli) {
        cariWishlistAktif(idWishlist).tandaiDibeli(tanggalBeli, false);
    }

    public Transaksi batalBeli(int idWishlist, LocalDate tanggal) {
        Wishlist w = cariWishlist(idWishlist);
        if (!w.isDibeli()) throw new DataTidakValidException("Wishlist \"" + w.getNama() + "\" belum dibeli.");
        Transaksi batal = null;
        if (w.isDariTabungan()) {
            Transaksi beli = cariTransaksiBeliTerakhir(idWishlist);
            if (beli != null) {
                batal = catat(tanggal, JenisTransaksi.BATAL_BELI, beli.getJumlah(),
                        "Batal beli " + w.getNama(), w.getId());
            }
        }
        w.batalDibeli();
        return batal;
    }

    public void hapusTransaksi(int idTransaksi) {
        Transaksi t = cariTransaksi(idTransaksi);
        long tersediaBaru = getTersedia() - t.pengaruhSaldo();
        if (tersediaBaru < 0) {
            throw new SaldoTidakCukupException("Transaksi tidak bisa dihapus karena Tersedia akan menjadi negatif ("
                    + Rupiah.format(tersediaBaru) + ").");
        }
        daftarTransaksi.remove(t);
    }

    public Wishlist cariWishlist(int id) {
        for (Wishlist w : daftarWishlist) if (w.getId() == id) return w;
        throw new DataTidakValidException("Wishlist dengan id " + id + " tidak ditemukan.");
    }

    private Wishlist cariWishlistAktif(int id) {
        Wishlist w = cariWishlist(id);
        if (w.isDibeli()) {
            throw new DataTidakValidException("Wishlist \"" + w.getNama() + "\" sudah dibeli. "
                    + "Batalkan pembelian dulu bila ingin mengubahnya.");
        }
        return w;
    }

    private Transaksi cariTransaksi(int id) {
        for (Transaksi t : daftarTransaksi) if (t.getId() == id) return t;
        throw new DataTidakValidException("Transaksi dengan id " + id + " tidak ditemukan.");
    }

    private Transaksi cariTransaksiBeliTerakhir(int idWishlist) {
        for (int i = daftarTransaksi.size() - 1; i >= 0; i--) {
            Transaksi t = daftarTransaksi.get(i);
            if (t.getJenis() == JenisTransaksi.BELI && t.getIdWishlist() == idWishlist) return t;
        }
        return null;
    }

    private Transaksi catat(LocalDate tanggal, JenisTransaksi jenis, long jumlah, String ket, int idWishlist) {
        Transaksi t = new Transaksi(idTransaksiBerikut(), tanggal, jenis, jumlah, ket, idWishlist);
        daftarTransaksi.add(t);
        return t;
    }

    private int idTransaksiBerikut() {
        int maks = 0;
        for (Transaksi t : daftarTransaksi) maks = Math.max(maks, t.getId());
        return maks + 1;
    }

    private int idWishlistBerikut() {
        int maks = 0;
        for (Wishlist w : daftarWishlist) maks = Math.max(maks, w.getId());
        return maks + 1;
    }
}