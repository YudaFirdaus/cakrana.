package com.cakrana.model;

import java.time.LocalDate;

/** Barang incaran dengan kotak tabungan. Pemilik: Anggota 3. */
public class Wishlist {
    private final int id;
    private final String nama;
    private final long harga;
    private final long nominalKotak;
    private int kotakTerisi;
    private boolean tercapai;
    private LocalDate tanggalBeli;

    public Wishlist(int id, String nama, long harga, long nominalKotak) {
        if (harga <= 0 || nominalKotak <= 0) {
            throw new IllegalArgumentException("Harga dan nominal kotak harus lebih dari 0");
        }
        this.id = id;
        this.nama = nama;
        this.harga = harga;
        this.nominalKotak = nominalKotak;
    }

    public int getId() { return id; }
    public String getNama() { return nama; }
    public long getHarga() { return harga; }
    public long getNominalKotak() { return nominalKotak; }
    public int getKotakTerisi() { return kotakTerisi; }
    public boolean isTercapai() { return tercapai; }
    public LocalDate getTanggalBeli() { return tanggalBeli; }

    public int totalKotak() { return (int) Math.ceil((double) harga / nominalKotak); }

    public int persen() { return Math.round(kotakTerisi * 100f / totalKotak()); }

    /** Menambah (atau mengurangi, jika negatif) kotak terisi, dibatasi 0..totalKotak. */
    public void isiKotak(int jumlah) {
        kotakTerisi = Math.max(0, Math.min(totalKotak(), kotakTerisi + jumlah));
    }

    public void tandaiTercapai(LocalDate tanggal) {
        this.tercapai = true;
        this.tanggalBeli = tanggal;
    }
}
