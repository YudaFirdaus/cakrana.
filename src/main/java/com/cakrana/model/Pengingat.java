package com.cakrana.model;

import java.time.LocalDateTime;

/**
 * Satu pengingat. 'awal' adalah kejadian pertama; kejadian berikutnya selalu dihitung
 * dari 'awal' (bukan dari kejadian sebelumnya) agar tanggal tidak bergeser,
 * misalnya pengingat bulanan tanggal 31 tetap kembali ke tanggal 31 setelah Februari.
 */
public class Pengingat {
    private final int id;
    private final int idAktivitas;          // 0 bila tidak terkait aktivitas
    private final String judul;
    private final LocalDateTime awal;
    private final Pengulangan pengulangan;
    private boolean aktif = true;
    private LocalDateTime terakhirBerdering;

    public Pengingat(int id, int idAktivitas, String judul, LocalDateTime awal, Pengulangan pengulangan) {
        this.id = id;
        this.idAktivitas = idAktivitas;
        this.judul = judul;
        this.awal = awal;
        this.pengulangan = pengulangan;
    }

    /** Konstruktor untuk memulihkan data dari file. */
    public Pengingat(int id, int idAktivitas, String judul, LocalDateTime awal, Pengulangan pengulangan,
                     boolean aktif, LocalDateTime terakhirBerdering) {
        this(id, idAktivitas, judul, awal, pengulangan);
        this.aktif = aktif;
        this.terakhirBerdering = terakhirBerdering;
    }

    public int getId() { return id; }
    public int getIdAktivitas() { return idAktivitas; }
    public String getJudul() { return judul; }
    public LocalDateTime getAwal() { return awal; }
    public Pengulangan getPengulangan() { return pengulangan; }
    public boolean isAktif() { return aktif; }
    public void setAktif(boolean aktif) { this.aktif = aktif; }
    public LocalDateTime getTerakhirBerdering() { return terakhirBerdering; }

    /** Kapan pengingat ini berdering berikutnya; null bila sudah tidak akan berdering lagi. */
    public LocalDateTime waktuBerikutnya() {
        if (terakhirBerdering == null) return awal;
        return kejadianSetelah(terakhirBerdering);
    }

    private LocalDateTime kejadianSetelah(LocalDateTime t) {
        if (pengulangan == Pengulangan.SEKALI) return null;
        long n = pengulangan.getSatuan().between(awal, t);
        if (n < 0) return awal;
        LocalDateTime kandidat = awal.plus(n, pengulangan.getSatuan());
        while (!kandidat.isAfter(t)) {
            n++;
            kandidat = awal.plus(n, pengulangan.getSatuan());
        }
        return kandidat;
    }

    public boolean isJatuhTempo(LocalDateTime sekarang) {
        if (!aktif) return false;
        LocalDateTime berikut = waktuBerikutnya();
        return berikut != null && !berikut.isAfter(sekarang);
    }

    /**
     * Dipanggil saat pengingat berdering. Kejadian yang terlewat (misalnya aplikasi
     * sedang tertutup) dilewati: pengingat berdering sekali, lalu lompat ke jadwal berikutnya.
     */
    public void tandaiBerdering(LocalDateTime sekarang) {
        terakhirBerdering = sekarang;
        if (pengulangan == Pengulangan.SEKALI) aktif = false;
    }
}
