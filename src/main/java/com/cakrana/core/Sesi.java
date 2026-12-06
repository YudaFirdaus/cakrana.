package com.cakrana.core;

import com.cakrana.model.Pengguna;
import com.cakrana.repository.FolderPengguna;

/** Singleton: mencatat siapa yang sedang login. Hanya ada SATU objek Sesi di seluruh aplikasi. */
public class Sesi {

    private static final Sesi INSTANCE = new Sesi();

    private Pengguna pengguna;
    private FolderPengguna folder;

    private Sesi() { } // konstruktor private: tidak ada yang bisa membuat Sesi baru

    public static Sesi getInstance() { return INSTANCE; }

    public void mulai(Pengguna pengguna, FolderPengguna folder) {
        this.pengguna = pengguna;
        this.folder = folder;
    }

    public void akhiri() {
        this.pengguna = null;
        this.folder = null;
    }

    public boolean isAktif() { return pengguna != null; }

    public Pengguna getPengguna() {
        periksaAktif();
        return pengguna;
    }

    public FolderPengguna getFolder() {
        periksaAktif();
        return folder;
    }

    private void periksaAktif() {
        if (pengguna == null) throw new IllegalStateException("Belum ada pengguna yang masuk.");
    }
}
