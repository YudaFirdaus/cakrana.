package com.cakrana.model;

import java.time.LocalTime;

/** Pilihan pengingat milik pengguna. Nanti dilebur ke kelas Pengaturan. Pemilik: Anggota 3. */
public class PengaturanPengingat {
    private boolean aktif = true;
    private boolean bunyi = true;
    private int menitSebelumTugas = 60;
    private Pengulangan pengulanganKebiasaan = Pengulangan.HARIAN;
    private LocalTime jamKebiasaan = LocalTime.of(7, 0);

    public boolean isAktif() { return aktif; }
    public void setAktif(boolean aktif) { this.aktif = aktif; }
    public boolean isBunyi() { return bunyi; }
    public void setBunyi(boolean bunyi) { this.bunyi = bunyi; }
    public int getMenitSebelumTugas() { return menitSebelumTugas; }
    public void setMenitSebelumTugas(int menit) {
        if (menit < 0) throw new IllegalArgumentException("Menit tidak boleh negatif");
        this.menitSebelumTugas = menit;
    }
    public Pengulangan getPengulanganKebiasaan() { return pengulanganKebiasaan; }
    public void setPengulanganKebiasaan(Pengulangan p) { this.pengulanganKebiasaan = p; }
    public LocalTime getJamKebiasaan() { return jamKebiasaan; }
    public void setJamKebiasaan(LocalTime jam) { this.jamKebiasaan = jam; }
}
