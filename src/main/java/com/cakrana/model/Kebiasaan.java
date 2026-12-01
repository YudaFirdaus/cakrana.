package com.cakrana.model;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Set;
import java.util.TreeSet;

/** Kebiasaan harian: mencatat tanggal-tanggal yang sudah dikerjakan. Pemilik: Anggota 2. */
public class Kebiasaan extends Aktivitas {
    private final Set<LocalDate> tanggalSelesai = new TreeSet<>();

    public Kebiasaan(int id, String nama) { super(id, nama); }

    public void tandai(LocalDate tanggal) { tanggalSelesai.add(tanggal); }
    public void batalkan(LocalDate tanggal) { tanggalSelesai.remove(tanggal); }
    public boolean isSelesaiPada(LocalDate tanggal) { return tanggalSelesai.contains(tanggal); }
    public Set<LocalDate> getTanggalSelesai() { return Collections.unmodifiableSet(tanggalSelesai); }

    /** Persentase hari yang selesai dari totalHari (misalnya hari berjalan bulan ini). */
    public int persen(int totalHari) {
        if (totalHari <= 0) return 0;
        return Math.round(tanggalSelesai.size() * 100f / totalHari);
    }

    @Override
    public String jenis() { return "Kebiasaan"; }
}
