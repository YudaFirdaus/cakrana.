package com.cakrana.model;

/** Seluruh pilihan pengguna. Memiliki PengaturanPengingat (composition). Disimpan di pengaturan.csv. */
public class Pengaturan {

    private final PengaturanPengingat pengingat = new PengaturanPengingat();
    private boolean startWithWindows = false; // Lapis 3, bawaan mati

    public PengaturanPengingat getPengingat() { return pengingat; }
    public boolean isStartWithWindows() { return startWithWindows; }
    public void setStartWithWindows(boolean nilai) { this.startWithWindows = nilai; }
}
