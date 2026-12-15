package com.cakrana.controller;

import com.cakrana.core.DataManager;
import com.cakrana.model.Pengaturan;
import com.cakrana.model.PengaturanPengingat;
import com.cakrana.repository.CsvRepository;
import com.cakrana.repository.FolderPengguna;
import com.cakrana.repository.KonverterPengaturan;
import com.cakrana.repository.Repository;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/** Jembatan View -> Pengaturan: pengingat, ekspor data, hapus semua data. */
public class PengaturanController {

    private static final String REG_RUN_KEY = "HKCU\\Software\\Microsoft\\Windows\\CurrentVersion\\Run";
    private static final String APP_NAME = "Cakrana";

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

    /** Mengatur opsi jalankan otomatis saat Windows menyala (via Windows Registry Run). */
    public void setStartWithWindows(boolean nilai) {
        pengaturan.setStartWithWindows(nilai);
        aturStartupWindows(nilai);
        simpanDanBeritahu();
    }

    /** Mendaftarkan atau menghapus Cakrana.exe pada daftar Startup Windows (HKCU Run). */
    private void aturStartupWindows(boolean aktif) {
        String os = System.getProperty("os.name", "").toLowerCase();
        if (!os.contains("win")) return;

        try {
            if (aktif) {
                Optional<String> exePath = cariLokasiExe();
                if (exePath.isEmpty()) return; // abaikan bila dijalankan dari IDE (java.exe)

                new ProcessBuilder(
                        "reg", "add", REG_RUN_KEY,
                        "/v", APP_NAME,
                        "/t", "REG_SZ",
                        "/d", "\"" + exePath.get() + "\"",
                        "/f"
                ).start().waitFor();
            } else {
                new ProcessBuilder(
                        "reg", "delete", REG_RUN_KEY,
                        "/v", APP_NAME,
                        "/f"
                ).start().waitFor();
            }
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) Thread.currentThread().interrupt();
        }
    }

    /** Mengambil path Cakrana.exe saat aplikasi berjalan sebagai hasil packaging (.exe). */
    private Optional<String> cariLokasiExe() {
        String appPath = System.getProperty("jpackage.app-path");
        if (appPath != null && appPath.toLowerCase().endsWith(".exe")) {
            return Optional.of(appPath);
        }
        return ProcessHandle.current().info().command()
                .filter(cmd -> cmd.toLowerCase().endsWith(".exe"))
                .filter(cmd -> !cmd.toLowerCase().endsWith("java.exe") && !cmd.toLowerCase().endsWith("javaw.exe"));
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
        aturStartupWindows(false);
        DataManager.getInstance().muatUntuk(folder);
        DataManager.getInstance().beritahu();
        return jumlah;
    }

    private void simpanDanBeritahu() {
        repo.simpanSemua(List.of(pengaturan));
        DataManager.getInstance().beritahu();
    }
}