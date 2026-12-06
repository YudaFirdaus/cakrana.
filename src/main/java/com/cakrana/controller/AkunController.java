package com.cakrana.controller;

import com.cakrana.core.AuthService;
import com.cakrana.core.DataManager;
import com.cakrana.core.Sesi;
import com.cakrana.model.Pengguna;

import java.nio.file.Path;

/** Jembatan View -> akun. Tampilan Login, Daftar, dan Profil memanggil method di sini. */
public class AkunController {

    private final AuthService auth;

    public AkunController() { this(new AuthService()); }

    public AkunController(AuthService auth) { this.auth = auth; }

    /** Daftar akun baru. Tidak otomatis masuk: View yang memutuskan (misalnya lanjut memanggil masuk). */
    public void daftar(String username, String password, String nama) {
        auth.daftar(username, password, nama);
    }

    /** Masuk, lalu data akun itu dimuat ke DataManager. */
    public void masuk(String username, String password) {
        auth.masuk(username, password);
        DataManager.getInstance().muatUntuk(Sesi.getInstance().getFolder());
        DataManager.getInstance().beritahu();
    }

    /** Keluar: data disimpan dulu, lalu DataManager dikosongkan. */
    public void keluar() {
        if (Sesi.getInstance().isAktif()) {
            DataManager.getInstance().simpan();
            DataManager.getInstance().kosongkan();
            auth.keluar();
            DataManager.getInstance().beritahu();
        }
    }

    /** Ubah nama tampilan dan (opsional) foto. Beri null pada fotoBaru bila foto tidak diganti. */
    public void ubahProfil(String namaBaru, Path fotoBaru) {
        auth.ubahNama(namaBaru);
        if (fotoBaru != null) auth.ubahFoto(fotoBaru);
        DataManager.getInstance().beritahu();
    }

    public void ubahPassword(String lama, String baru) {
        auth.gantiPassword(lama, baru);
    }

    /** View wajib meminta konfirmasi password sebelum memanggil ini. */
    public void hapusAkun(String password) {
        DataManager.getInstance().kosongkan();
        auth.hapusAkun(password);
        DataManager.getInstance().beritahu();
    }

    // ---------- untuk tampilan Profil ----------
    public boolean adaPenggunaAktif() { return Sesi.getInstance().isAktif(); }
    public Pengguna getPengguna() { return Sesi.getInstance().getPengguna(); }
}
