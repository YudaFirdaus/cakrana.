package com.cakrana.model;

/** Kelas induk (abstract) untuk Kebiasaan dan Tugas. Pemilik: Anggota 2. */
public abstract class Aktivitas {
    private final int id;
    private String nama;
    private boolean selesai;

    protected Aktivitas(int id, String nama) {
        this.id = id;
        this.nama = nama;
    }

    public int getId() { return id; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public boolean isSelesai() { return selesai; }
    public void setSelesai(boolean selesai) { this.selesai = selesai; }

    /** Dipakai untuk polymorphism: tiap turunan menyebut jenisnya sendiri. */
    public abstract String jenis();
}
