package com.cakrana.model;

import java.util.Objects;
import java.util.UUID;

public abstract class Aktivitas {
    private final String id;
    private String nama;

    // Konstruktor untuk aktivitas baru (ID dibuat otomatis)
    protected Aktivitas(String nama) {
        this(UUID.randomUUID().toString(), nama);
    }

    // Konstruktor untuk memuat data lama yang sudah punya ID (dari CSV)
    protected Aktivitas(String id, String nama) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID aktivitas tidak boleh kosong.");
        }
        this.id = id;
        setNama(nama);
    }

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama aktivitas tidak boleh kosong.");
        }
        // Aturan Bagian 7: pemisah CSV adalah ';', jadi ';' di dalam teks diganti ','
        this.nama = nama.replace(";", ",").trim();
    }

    // Wajib diisi oleh Kebiasaan, Tugas, dan Jadwal
    public abstract String jenis();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Aktivitas that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
