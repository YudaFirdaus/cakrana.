package com.cakrana.view;

import com.cakrana.controller.AkunController;
import com.cakrana.core.DataManager;
import com.cakrana.core.PengingatService;
import com.cakrana.core.Sesi;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class MainApp extends Application {

    private Scene sceneUtama;
    private BorderPane kanvasUtama;
    private Sidebar sidebar;
    private final AkunController akunController = new AkunController();

    @Override
    public void start(Stage stage) {
        PengingatService service = PengingatService.getInstance(); // mendaftarkan pendengar notifikasi sistem
        service.daftarkan(new NotifikasiPengingat());
        service.mulai();

        SplashVIew splashAwal = new SplashVIew(
                "Pengatur Aktivitas Harianmu",
                2.2,
                this::tampilkanLogin
        );
        sceneUtama = new Scene(splashAwal, 1280, 720);

        var urlCss = getClass().getResource("/cakrana.css");
        if (urlCss != null) {
            sceneUtama.getStylesheets().add(urlCss.toExternalForm());
        } else {
            System.err.println("Peringatan: /cakrana.css tidak ditemukan!");
        }

        var urlLogo = getClass().getResource("/images/logo.png");
        if (urlLogo != null) {
            stage.getIcons().add(new javafx.scene.image.Image(urlLogo.toExternalForm()));
        }

        stage.setTitle("Cakrana");
        stage.setMinWidth(800);
        stage.setMinHeight(480);
        stage.setScene(sceneUtama);
        stage.show();
    }

    @Override
    public void stop() {
        if (Sesi.getInstance().isAktif()) {
            DataManager.getInstance().simpan();
        }
        PengingatService.getInstance().berhenti();
        NotifikasiSistem.bersihkan();
    }

    private void tampilkanLogin() {
        LoginView loginView = new LoginView(
                this::tampilkanSplashMasuk,
                this::tampilkanDaftar
        );
        sceneUtama.setRoot(loginView); // mengganti tampilan layar ke halaman Login
    }

    private void tampilkanDaftar() {
        DaftarView daftarView = new DaftarView(
                this::tampilkanSplashMasuk,
                this::tampilkanLogin
        );
        sceneUtama.setRoot(daftarView);
    }

    private void tampilkanSplashMasuk() {
        String nama = Sesi.getInstance().isAktif()
                ? Sesi.getInstance().getPengguna().getNama()
                : "Pengguna";

        SplashVIew splashMasuk = new SplashVIew(
                "Menyiapkan ruang kerja " + nama + "...",
                1.6,
                this::masukKeAplikasiUtama
        );
        sceneUtama.setRoot(splashMasuk); // menampilkan splash transisi sebelum masuk ke Beranda
    }

    private void masukKeAplikasiUtama() {
        kanvasUtama = new BorderPane();
        kanvasUtama.getStyleClass().add("kanvas-utama");

        sidebar = new Sidebar(
                this::bukaHalaman,
                () -> {
                    akunController.keluar();
                    tampilkanLogin();
                }
        );

        kanvasUtama.setLeft(sidebar);
        bukaHalaman("Beranda");
        sceneUtama.setRoot(kanvasUtama);
    }

    public void bukaHalaman(String namaHalaman) {
        sidebar.tandaiMenuAktif(namaHalaman);

        switch (namaHalaman) {
            case "Beranda" -> kanvasUtama.setCenter(new BerandaView());
            case "Kebiasaan" -> kanvasUtama.setCenter(new KebiasaanView());
            case "Agenda" -> kanvasUtama.setCenter(new AgendaView());
            case "Tabungan" -> kanvasUtama.setCenter(new TabunganView());
            case "Profil" -> kanvasUtama.setCenter(new ProfilView(this::tampilkanLogin));
            case "Pengaturan" -> kanvasUtama.setCenter(new PengaturanView());
            default -> kanvasUtama.setCenter(new BerandaView());
        }
    }
}