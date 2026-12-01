package com.cakrana.core;

import com.cakrana.model.Aktivitas;
import com.cakrana.model.PengaturanPengingat;
import com.cakrana.model.Tabungan;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Pola SINGLETON + subjek OBSERVER: satu-satunya penyimpan data di memori. Pemilik: Anggota 2. */
public class DataManager {
    private static DataManager instance;

    private final List<Aktivitas> aktivitas = new ArrayList<>();
    private final Tabungan tabungan = new Tabungan();
    private final PengaturanPengingat pengaturanPengingat = new PengaturanPengingat();
    private final List<Pengamat> pengamat = new ArrayList<>();
    private int idBerikut = 1;

    private DataManager() { }

    public static DataManager getInstance() {
        if (instance == null) instance = new DataManager();
        return instance;
    }

    public int idBaru() { return idBerikut++; }

    public void daftarkan(Pengamat p) { pengamat.add(p); }

    public List<Aktivitas> getAktivitas() { return Collections.unmodifiableList(aktivitas); }

    public Tabungan getTabungan() { return tabungan; }

    public PengaturanPengingat getPengaturanPengingat() { return pengaturanPengingat; }

    public Aktivitas cari(int id) {
        for (Aktivitas a : aktivitas) {
            if (a.getId() == id) return a;
        }
        return null;
    }

    public void tambah(Aktivitas a) {
        aktivitas.add(a);
        idBerikut = Math.max(idBerikut, a.getId() + 1);
        beritahu();
    }

    public void hapus(int id) {
        aktivitas.removeIf(a -> a.getId() == id);
        beritahu();
    }

    /** Dipakai setelah membaca dari file (Repository). */
    public void muatAktivitas(List<Aktivitas> data) {
        aktivitas.clear();
        aktivitas.addAll(data);
        for (Aktivitas a : data) idBerikut = Math.max(idBerikut, a.getId() + 1);
        beritahu();
    }

    /** Memberi tahu semua tampilan bahwa data berubah. */
    public void beritahu() {
        for (Pengamat p : new ArrayList<>(pengamat)) p.diperbarui();
    }
}
