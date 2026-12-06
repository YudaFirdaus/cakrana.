package com.cakrana.model;

import com.cakrana.exception.DataTidakValidException;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;
import java.util.Set;
import java.util.TreeSet;

/**
 * Satu barang impian. Harganya "dipecah" menjadi kotak-kotak tabungan.
 * Kotak yang dicentang = uang yang disisihkan (dialokasikan) dari saldo.
 *
 * Method yang mengubah isi sengaja package-private: pengubahnya harus lewat Tabungan,
 * karena Tabungan yang memeriksa apakah uang "Tersedia" cukup.
 */
public class Wishlist {

    public static final int BATAS_PERINGATAN_KOTAK = 500;

    private final int id;
    private String nama;
    private long harga;
    private long nominalKotak;
    private final Set<Integer> kotakTercentang = new TreeSet<>(); // nomor kotak mulai 0
    private boolean dibeli;
    private LocalDate tanggalBeli;   // null bila belum dibeli
    private boolean dariTabungan;    // true bila dibeli memakai uang tabungan

    /** Untuk wishlist baru. */
    public Wishlist(int id, String nama, long harga, long nominalKotak) {
        this(id, nama, harga, nominalKotak, Collections.emptyList(), false, null, false);
    }

    /** Untuk memulihkan dari file CSV. */
    public Wishlist(int id, String nama, long harga, long nominalKotak, Collection<Integer> kotak,
                    boolean dibeli, LocalDate tanggalBeli, boolean dariTabungan) {
        periksa(nama, harga, nominalKotak);
        this.id = id;
        this.nama = nama.trim();
        this.harga = harga;
        this.nominalKotak = nominalKotak;
        int jumlah = jumlahKotak();
        for (int k : kotak) {
            if (k < 0 || k >= jumlah) {
                throw new DataTidakValidException("Nomor kotak " + k + " di luar batas (0 sampai " + (jumlah - 1) + ").");
            }
            kotakTercentang.add(k);
        }
        this.dibeli = dibeli;
        this.tanggalBeli = tanggalBeli;
        this.dariTabungan = dariTabungan;
    }

    private static void periksa(String nama, long harga, long nominal) {
        if (nama == null || nama.isBlank()) throw new DataTidakValidException("Nama wishlist wajib diisi.");
        if (harga <= 0) throw new DataTidakValidException("Harga harus lebih dari 0.");
        if (nominal <= 0) throw new DataTidakValidException("Nominal kotak harus lebih dari 0.");
    }

    // ---------- hitungan kotak (aturan 2 dan 3) ----------

    /** Jumlah kotak = pembulatan ke atas dari harga / nominal kotak. */
    public int jumlahKotak() {
        return (int) ((harga + nominalKotak - 1) / nominalKotak);
    }

    /** Semua kotak bernilai nominal, kecuali kotak terakhir bernilai sisanya. */
    public long nilaiKotak(int indeks) {
        int n = jumlahKotak();
        if (indeks < 0 || indeks >= n) {
            throw new DataTidakValidException("Kotak nomor " + indeks + " tidak ada.");
        }
        return indeks == n - 1 ? harga - nominalKotak * (n - 1) : nominalKotak;
    }

    /** Peringatan (bukan larangan) bila kotak lebih dari 500. */
    public boolean adaPeringatanKotak() {
        return jumlahKotak() > BATAS_PERINGATAN_KOTAK;
    }

    // ---------- alokasi ----------

    /** Jumlah uang yang disisihkan oleh kotak tercentang. */
    public long teralokasi() {
        long total = 0;
        for (int k : kotakTercentang) total += nilaiKotak(k);
        return total;
    }

    public boolean isKotakTercentang(int indeks) { return kotakTercentang.contains(indeks); }
    public int jumlahKotakTercentang() { return kotakTercentang.size(); }
    public Set<Integer> getKotakTercentang() { return Collections.unmodifiableSet(kotakTercentang); }

    /** Nominal terkunci setelah ada kotak yang tercentang (aturan 4). */
    public boolean isNominalTerkunci() { return !kotakTercentang.isEmpty(); }

    // ---------- getter ----------

    public int getId() { return id; }
    public String getNama() { return nama; }
    public long getHarga() { return harga; }
    public long getNominalKotak() { return nominalKotak; }
    public boolean isDibeli() { return dibeli; }
    public LocalDate getTanggalBeli() { return tanggalBeli; }
    public boolean isDariTabungan() { return dariTabungan; }

    // ---------- pengubah (hanya untuk Tabungan) ----------

    void centang(int indeks) {
        nilaiKotak(indeks); // sekadar memeriksa nomor kotak
        kotakTercentang.add(indeks);
    }

    void lepas(int indeks) { kotakTercentang.remove(indeks); }

    void ubahNama(String namaBaru) {
        if (namaBaru == null || namaBaru.isBlank()) throw new DataTidakValidException("Nama wishlist wajib diisi.");
        this.nama = namaBaru.trim();
    }

    /** Harga boleh diubah. Kotak yang jadi tidak ada lagi (nomornya kelebihan) otomatis terlepas. */
    void ubahHarga(long hargaBaru) {
        if (hargaBaru <= 0) throw new DataTidakValidException("Harga harus lebih dari 0.");
        this.harga = hargaBaru;
        int n = jumlahKotak();
        kotakTercentang.removeIf(k -> k >= n);
    }

    void ubahNominal(long nominalBaru) {
        if (isNominalTerkunci()) {
            throw new DataTidakValidException("Nominal kotak terkunci karena sudah ada kotak yang dicentang. "
                    + "Lepas semua centang dulu.");
        }
        if (nominalBaru <= 0) throw new DataTidakValidException("Nominal kotak harus lebih dari 0.");
        this.nominalKotak = nominalBaru;
    }

    /** Dibeli: alokasi dilepas (semua kotak dikosongkan). */
    void tandaiDibeli(LocalDate tanggal, boolean dariTabungan) {
        this.dibeli = true;
        this.tanggalBeli = tanggal;
        this.dariTabungan = dariTabungan;
        kotakTercentang.clear();
    }

    /** Batal beli: kembali ke wishlist dengan kotak kosong. */
    void batalDibeli() {
        this.dibeli = false;
        this.tanggalBeli = null;
        this.dariTabungan = false;
        kotakTercentang.clear();
    }

    // ---------- cadangan untuk membatalkan perubahan ----------

    Wishlist salinan() {
        return new Wishlist(id, nama, harga, nominalKotak, kotakTercentang, dibeli, tanggalBeli, dariTabungan);
    }

    void pulihkanDari(Wishlist lain) {
        this.nama = lain.nama;
        this.harga = lain.harga;
        this.nominalKotak = lain.nominalKotak;
        this.kotakTercentang.clear();
        this.kotakTercentang.addAll(lain.kotakTercentang);
        this.dibeli = lain.dibeli;
        this.tanggalBeli = lain.tanggalBeli;
        this.dariTabungan = lain.dariTabungan;
    }
}
