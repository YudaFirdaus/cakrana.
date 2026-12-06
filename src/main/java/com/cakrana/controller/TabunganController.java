package com.cakrana.controller;

import com.cakrana.core.DataManager;
import com.cakrana.model.Tabungan;
import com.cakrana.model.Transaksi;
import com.cakrana.model.Wishlist;
import com.cakrana.repository.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Jembatan View -> Tabungan. View hanya memanggil method di sini.
 * Setiap perubahan: (1) aturan dijalankan oleh Tabungan, (2) disimpan ke CSV, (3) DataManager.beritahu()
 * agar semua View menyegarkan diri. Bila aturan dilanggar, exception dilempar dan TIDAK ada yang disimpan.
 */
public class TabunganController {

    private final Tabungan tabungan;
    private final Repository<Transaksi> repoTransaksi;
    private final Repository<Wishlist> repoWishlist;

    public TabunganController(Tabungan tabungan, Repository<Transaksi> repoTransaksi, Repository<Wishlist> repoWishlist) {
        this.tabungan = tabungan;
        this.repoTransaksi = repoTransaksi;
        this.repoWishlist = repoWishlist;
    }

    /** Membuat controller untuk satu akun: data dibaca dari transaksi.csv dan wishlist.csv. */
    public static TabunganController untuk(FolderPengguna folder) {
        Repository<Transaksi> rt = new CsvRepository<>(folder.fileTransaksi(), new KonverterTransaksi());
        Repository<Wishlist> rw = new CsvRepository<>(folder.fileWishlist(), new KonverterWishlist());
        return new TabunganController(new Tabungan(rt.muatSemua(), rw.muatSemua()), rt, rw);
    }

    // ---------- besaran untuk ditampilkan ----------
    public long getSaldo() { return tabungan.getSaldo(); }
    public long getTersedia() { return tabungan.getTersedia(); }
    public long getTeralokasi() { return tabungan.getTeralokasi(); }

    /** Riwayat, yang terbaru di atas. */
    public List<Transaksi> getRiwayat() {
        List<Transaksi> daftar = new ArrayList<>(tabungan.getDaftarTransaksi());
        Collections.reverse(daftar);
        return daftar;
    }

    /** Tab Wishlist: yang belum dibeli. */
    public List<Wishlist> getWishlist() {
        return tabungan.getDaftarWishlist().stream().filter(w -> !w.isDibeli()).toList();
    }

    /** Tab Tercapai: yang sudah dibeli. */
    public List<Wishlist> getTercapai() {
        return tabungan.getDaftarWishlist().stream().filter(Wishlist::isDibeli).toList();
    }

    /** Pesan peringatan bila kotak lebih dari 500, atau null bila aman. Untuk ditampilkan sebelum menyimpan. */
    public String getPeringatanKotak(long harga, long nominalKotak) {
        if (harga <= 0 || nominalKotak <= 0) return null;
        long jumlah = (harga + nominalKotak - 1) / nominalKotak;
        if (jumlah > Wishlist.BATAS_PERINGATAN_KOTAK) {
            return "Jumlah kotak " + jumlah + " lebih dari " + Wishlist.BATAS_PERINGATAN_KOTAK
                    + ". Pertimbangkan nominal kotak yang lebih besar.";
        }
        return null;
    }

    // ---------- aksi ----------
    public void setor(long jumlah, String keterangan) { setor(LocalDate.now(), jumlah, keterangan); }

    public void setor(LocalDate tanggal, long jumlah, String keterangan) {
        tabungan.setor(tanggal, jumlah, keterangan);
        selesai();
    }

    public void tarik(long jumlah, String keterangan) { tarik(LocalDate.now(), jumlah, keterangan); }

    public void tarik(LocalDate tanggal, long jumlah, String keterangan) {
        tabungan.tarik(tanggal, jumlah, keterangan);
        selesai();
    }

    public Wishlist tambahWishlist(String nama, long harga, long nominalKotak) {
        Wishlist w = tabungan.tambahWishlist(nama, harga, nominalKotak);
        selesai();
        return w;
    }

    public void ubahWishlist(int idWishlist, String nama, long harga) {
        tabungan.ubahWishlist(idWishlist, nama, harga);
        selesai();
    }

    public void ubahNominalKotak(int idWishlist, long nominalBaru) {
        tabungan.ubahNominalKotak(idWishlist, nominalBaru);
        selesai();
    }

    public void hapusWishlist(int idWishlist) {
        tabungan.hapusWishlist(idWishlist);
        selesai();
    }

    public void centangKotak(int idWishlist, int indeks) {
        tabungan.centangKotak(idWishlist, indeks);
        selesai();
    }

    public void lepasKotak(int idWishlist, int indeks) {
        tabungan.lepasKotak(idWishlist, indeks);
        selesai();
    }

    public void beliDariTabungan(int idWishlist, LocalDate tanggal) {
        tabungan.beliDariTabungan(idWishlist, tanggal);
        selesai();
    }

    public void beliDariUangLain(int idWishlist, LocalDate tanggalBeli) {
        tabungan.beliDariUangLain(idWishlist, tanggalBeli);
        selesai();
    }

    public void batalBeli(int idWishlist) {
        tabungan.batalBeli(idWishlist, LocalDate.now());
        selesai();
    }

    /** View wajib meminta konfirmasi pengguna sebelum memanggil ini. */
    public void hapusTransaksi(int idTransaksi) {
        tabungan.hapusTransaksi(idTransaksi);
        selesai();
    }

    private void selesai() {
        repoTransaksi.simpanSemua(tabungan.getDaftarTransaksi());
        repoWishlist.simpanSemua(tabungan.getDaftarWishlist());
        DataManager.getInstance().beritahu();
    }
}
