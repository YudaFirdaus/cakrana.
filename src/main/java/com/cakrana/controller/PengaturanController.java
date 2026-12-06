package com.cakrana.controller;

import com.cakrana.core.DataManager;
import com.cakrana.model.Pengaturan;
import com.cakrana.model.PengaturanPengingat;
import com.cakrana.repository.CsvRepository;
import com.cakrana.repository.FolderPengguna;
import com.cakrana.repository.KonverterPengaturan;
import com.cakrana.repository.Repository;

import java.nio.file.Path;
import java.time.LocalTime;
import java.util.List;

/** Jembatan View -> Pengaturan: pengingat, ekspor data, hapus semua data. */
public class PengaturanController {

    private final FolderPengguna folder;
    private final Repository<Pengaturan> repo;
    private final Pengaturan pengaturan;

    public PengaturanController(FolderPengguna folder) {
        this.folder = folder;
        this.repo = new CsvRepository<>(folder.filePengaturan(), new KonverterPengaturan());
        List<Pengaturan> isi = repo.muatSemua();
        this.pengaturan = isi.isEmpty() ? new Pengaturan() : isi.get(0); // belum ada file = nilai bawaan
    }

    public Pengaturan getPengaturan() { return pengaturan; }
    public PengaturanPengingat getPengingat() { return pengaturan.getPengingat(); }

    public void ubahPengingat(boolean aktif, boolean bunyi, LocalTime jamPagi, String polaBawaanTugas) {
        PengaturanPengingat p = pengaturan.getPengingat();
        // simpan nilai lama, supaya bila ada nilai salah (misalnya pola tak dikenal) semuanya dibatalkan
        boolean aktifLama = p.isAktif(), bunyiLama = p.isBunyi();
        LocalTime jamLama = p.getJamPagiBawaan();
        String polaLama = p.getPolaBawaanTugas();
        try {
            p.setAktif(aktif);
            p.setBunyi(bunyi);
            p.setJamPagiBawaan(jamPagi);
            p.setPolaBawaanTugas(polaBawaanTugas);
        } catch (RuntimeException e) {
            p.setAktif(aktifLama);
            p.setBunyi(bunyiLama);
            p.setJamPagiBawaan(jamLama);
            p.setPolaBawaanTugas(polaLama);
            throw e;
        }
        simpanDanBeritahu();
    }

    /** Lapis 3. */
    public void setStartWithWindows(boolean nilai) {
        pengaturan.setStartWithWindows(nilai);
        simpanDanBeritahu();
    }

    /** Ekspor semua CSV akun ke folder pilihan pengguna. Mengembalikan jumlah file yang disalin. */
    public int eksporData(Path folderTujuan) {
        return folder.eksporKe(folderTujuan);
    }

    /**
     * Hapus semua data akun (semua CSV). Akun dan foto tetap ada.
     * View wajib meminta konfirmasi dulu. DataManager (Syakur) harus memuat ulang datanya setelah ini.
     */
    public int hapusSemuaData() {
        int jumlah = folder.hapusSemuaData();
        pengaturan.getPengingat().setAktif(true); // kembali ke nilai bawaan
        pengaturan.getPengingat().setBunyi(true);
        pengaturan.getPengingat().setJamPagiBawaan(LocalTime.of(7, 0));
        pengaturan.getPengingat().setPolaBawaanTugas(PengaturanPengingat.TANPA);
        pengaturan.setStartWithWindows(false);
        DataManager.getInstance().muatUntuk(folder);
        DataManager.getInstance().beritahu();
        return jumlah;
    }

    private void simpanDanBeritahu() {
        repo.simpanSemua(List.of(pengaturan));
        DataManager.getInstance().beritahu();
    }
}
