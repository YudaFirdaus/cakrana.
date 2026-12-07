package com.cakrana.view;

import com.cakrana.controller.PengaturanController;
import com.cakrana.core.DataManager;
import com.cakrana.core.Sesi;
import com.cakrana.model.PengaturanPengingat;
import com.cakrana.repository.FolderPengguna;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.DirectoryChooser;

import java.io.File;
import java.time.LocalTime;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

public class PengaturanView extends ScrollPane {

    private final PengaturanController controller;

    public PengaturanView() {
        FolderPengguna folder = Sesi.getInstance().isAktif()
                ? Sesi.getInstance().getFolder()
                : (DataManager.getInstance().getFolderAktif() != null
                ? DataManager.getInstance().getFolderAktif()
                : new FolderPengguna("default_user"));
        folder.buat();
        this.controller = new PengaturanController(folder);

        getStyleClass().add("scroll-transparan");
        setFitToWidth(true);

        VBox areaTengah = new VBox(20);
        areaTengah.setPadding(new Insets(24));

        Label judulHalaman = new Label("Pengaturan");
        judulHalaman.getStyleClass().add("judul-halaman");

        PengaturanPengingat pengingat = controller.getPengingat();

        // --- Tata Letak Utama 2 Kolom Sesuai Rancangan PPT ---
        HBox barisUtama = new HBox(20);
        barisUtama.setAlignment(Pos.TOP_LEFT);

        // 1. Kolom Kiri: Kartu Pengingat
        VBox kartuPengingat = new VBox(16);
        kartuPengingat.setPadding(new Insets(22, 24, 22, 24));
        kartuPengingat.getStyleClass().add("kartu");
        HBox.setHgrow(kartuPengingat, Priority.ALWAYS);

        Label judulPengingat = new Label("Pengingat");
        judulPengingat.getStyleClass().add("judul-kartu");

        AtomicBoolean statusAktif = new AtomicBoolean(pengingat.isAktif());
        AtomicBoolean statusBunyi = new AtomicBoolean(pengingat.isBunyi());
        AtomicBoolean statusWindows = new AtomicBoolean(controller.getPengaturan().isStartWithWindows());
        AtomicBoolean sedangReset = new AtomicBoolean(false);

        ComboBox<String> cbJamPagi = new ComboBox<>();
        for (int j = 0; j < 24; j++) cbJamPagi.getItems().add(String.format("%02d", j));
        cbJamPagi.setValue(String.format("%02d", pengingat.getJamPagiBawaan().getHour()));
        cbJamPagi.setPrefWidth(72);
        cbJamPagi.setMinWidth(72);
        cbJamPagi.getStyleClass().add("input-form");

        ComboBox<String> cbMenitPagi = new ComboBox<>();
        for (int m = 0; m < 60; m++) cbMenitPagi.getItems().add(String.format("%02d", m));
        cbMenitPagi.setValue(String.format("%02d", pengingat.getJamPagiBawaan().getMinute()));
        cbMenitPagi.setPrefWidth(72);
        cbMenitPagi.setMinWidth(72);
        cbMenitPagi.getStyleClass().add("input-form");

        ComboBox<String> cbPolaTugas = new ComboBox<>();
        cbPolaTugas.getItems().addAll(
                PengaturanPengingat.TANPA,
                PengaturanPengingat.SEKALI,
                PengaturanPengingat.BEBERAPA,
                PengaturanPengingat.SETIAP_HARI
        );
        cbPolaTugas.setValue(pengingat.getPolaBawaanTugas());
        cbPolaTugas.getStyleClass().add("input-form");

        Label lblStatusPengingat = new Label();
        lblStatusPengingat.setVisible(false);
        lblStatusPengingat.setManaged(false);

        Runnable simpanOtomatis = () -> {
            if (sedangReset.get()) return;
            try {
                LocalTime jamBaru = LocalTime.of(
                        Integer.parseInt(cbJamPagi.getValue()),
                        Integer.parseInt(cbMenitPagi.getValue())
                );
                controller.ubahPengingat(
                        statusAktif.get(),
                        statusBunyi.get(),
                        jamBaru,
                        cbPolaTugas.getValue()
                );
                controller.setStartWithWindows(statusWindows.get());

                DataManager.getInstance().getPengaturanPengingat().setAktif(statusAktif.get());
                DataManager.getInstance().getPengaturanPengingat().setBunyi(statusBunyi.get());
                DataManager.getInstance().getPengaturanPengingat().setJamPagiBawaan(jamBaru);
                DataManager.getInstance().getPengaturanPengingat().setPolaBawaanTugas(cbPolaTugas.getValue());

                lblStatusPengingat.setText("Pengaturan tersimpan");
                lblStatusPengingat.setStyle("-fx-text-fill: #15803D; -fx-font-size: 12px; -fx-font-weight: bold;");
                lblStatusPengingat.setVisible(true);
                lblStatusPengingat.setManaged(true);
            } catch (RuntimeException ex) {
                lblStatusPengingat.setText(ex.getMessage());
                lblStatusPengingat.setStyle("-fx-text-fill: #DC2626; -fx-font-size: 12px;");
                lblStatusPengingat.setVisible(true);
                lblStatusPengingat.setManaged(true);
            }
        };

        SakelarToggle toggleAktif = buatSakelar(statusAktif.get(), nilai -> {
            statusAktif.set(nilai);
            simpanOtomatis.run();
        });

        SakelarToggle toggleBunyi = buatSakelar(statusBunyi.get(), nilai -> {
            statusBunyi.set(nilai);
            simpanOtomatis.run();
        });

        SakelarToggle toggleWindows = buatSakelar(statusWindows.get(), nilai -> {
            statusWindows.set(nilai);
            simpanOtomatis.run();
        });

        cbJamPagi.setOnAction(e -> simpanOtomatis.run());
        cbMenitPagi.setOnAction(e -> simpanOtomatis.run());
        cbPolaTugas.setOnAction(e -> simpanOtomatis.run());

        HBox barisAktif = buatBarisPengaturan("Pengingat aktif", toggleAktif.wadah);
        HBox barisBunyi = buatBarisPengaturan("Bunyi", toggleBunyi.wadah);
        HBox barisWindows = buatBarisPengaturan("Jalankan saat Windows menyala", toggleWindows.wadah);

        HBox pemilihJam = new HBox(6, cbJamPagi, new Label(":"), cbMenitPagi);
        pemilihJam.setAlignment(Pos.CENTER_RIGHT);
        HBox barisJamPagi = buatBarisPengaturan("Jam pagi bawaan", pemilihJam);

        HBox barisPolaTugas = buatBarisPengaturan("Pola tugas baru", cbPolaTugas);

        Button btnUjiNotifikasi = new Button("Uji notifikasi");
        btnUjiNotifikasi.getStyleClass().add("tombol-baris-sekunder");
        btnUjiNotifikasi.setOnAction(e -> {
            if (statusBunyi.get()) {
                NotifikasiSistem.bunyi();
            }
            NotifikasiSistem.tampilkan("Cakrana", "Uji coba notifikasi pengingat berhasil.");
            Alert dialogUji = new Alert(Alert.AlertType.INFORMATION);
            dialogUji.setTitle("Pengingat Cakrana");
            dialogUji.setHeaderText("Uji Coba Notifikasi");
            dialogUji.setContentText("Suara dan notifikasi sistem aktif sesuai pengaturanmu.");
            dialogUji.show();
        });

        Region pendorongFooter = new Region();
        HBox.setHgrow(pendorongFooter, Priority.ALWAYS);
        HBox barisFooterPengingat = new HBox(10, lblStatusPengingat, pendorongFooter, btnUjiNotifikasi);
        barisFooterPengingat.setAlignment(Pos.CENTER_LEFT);

        kartuPengingat.getChildren().addAll(
                judulPengingat,
                barisAktif,
                barisBunyi,
                barisWindows,
                barisJamPagi,
                barisPolaTugas,
                barisFooterPengingat
        );

        // 2. Kolom Kanan: Kartu Data + Kartu Info Versi
        VBox kolomKanan = new VBox(18);
        kolomKanan.setPrefWidth(360);
        kolomKanan.setMinWidth(320);

        VBox kartuData = new VBox(16);
        kartuData.setPadding(new Insets(22, 24, 22, 24));
        kartuData.getStyleClass().add("kartu");

        Label judulData = new Label("Data");
        judulData.getStyleClass().add("judul-kartu");

        Button btnEkspor = new Button("Ekspor");
        btnEkspor.getStyleClass().add("tombol-sekunder");
        btnEkspor.setStyle("-fx-padding: 6 18; -fx-font-size: 13px;");
        btnEkspor.setOnAction(e -> {
            DirectoryChooser chooser = new DirectoryChooser();
            chooser.setTitle("Pilih Folder Tujuan Ekspor");
            File folderTujuan = chooser.showDialog(getScene() != null ? getScene().getWindow() : null);
            if (folderTujuan != null) {
                int jumlah = controller.eksporData(folderTujuan.toPath());
                Alert info = new Alert(Alert.AlertType.INFORMATION,
                        "Berhasil mengekspor " + jumlah + " berkas CSV ke:\n" + folderTujuan.getAbsolutePath());
                info.showAndWait();
            }
        });
        HBox barisEkspor = buatBarisPengaturan("Ekspor data (CSV)", btnEkspor);

        Button btnReset = new Button("Hapus");
        btnReset.getStyleClass().add("tombol-baris-hapus");
        btnReset.setStyle("-fx-padding: 6 18; -fx-font-size: 13px;");
        btnReset.setOnAction(e -> {
            Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION);
            konfirmasi.setTitle("Hapus Semua Data");
            konfirmasi.setHeaderText("Kosongkan seluruh data aktivitas akun ini?");
            konfirmasi.setContentText("Tindakan ini tidak dapat dibatalkan.");
            Optional<ButtonType> hasil = konfirmasi.showAndWait();
            if (hasil.isPresent() && hasil.get() == ButtonType.OK) {
                int terhapus = controller.hapusSemuaData();
                sedangReset.set(true);
                statusAktif.set(true);
                statusBunyi.set(true);
                statusWindows.set(false);
                toggleAktif.setAktif(true);
                toggleBunyi.setAktif(true);
                toggleWindows.setAktif(false);
                cbJamPagi.setValue("07");
                cbMenitPagi.setValue("00");
                cbPolaTugas.setValue(PengaturanPengingat.TANPA);
                sedangReset.set(false);

                Alert info = new Alert(Alert.AlertType.INFORMATION,
                        "Selesai. " + terhapus + " berkas data telah dikosongkan.");
                info.showAndWait();
            }
        });
        HBox barisReset = buatBarisPengaturan("Hapus semua data", btnReset);

        kartuData.getChildren().addAll(judulData, barisEkspor, barisReset);

        // Kartu Info Versi di Kanan Bawah
        VBox kartuVersi = new VBox(4);
        kartuVersi.setPadding(new Insets(18, 24, 18, 24));
        kartuVersi.getStyleClass().add("kartu");

        Label lblVersi = new Label("Cakrana · versi 1.0");
        lblVersi.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");

        Label lblPembuat = new Label("Made by Kelompok 4");
        lblPembuat.getStyleClass().add("label-redup");

        kartuVersi.getChildren().addAll(lblVersi, lblPembuat);

        kolomKanan.getChildren().addAll(kartuData, kartuVersi);
        barisUtama.getChildren().addAll(kartuPengingat, kolomKanan);

        areaTengah.getChildren().addAll(judulHalaman, barisUtama);
        setContent(areaTengah);
    }

    private HBox buatBarisPengaturan(String teksLabel, javafx.scene.Node kontrolKanan) {
        HBox baris = new HBox(12);
        baris.setAlignment(Pos.CENTER_LEFT);
        Label label = new Label(teksLabel);
        label.setStyle("-fx-text-fill: #1E293B; -fx-font-size: 14px;");
        Region pendorong = new Region();
        HBox.setHgrow(pendorong, Priority.ALWAYS);
        baris.getChildren().addAll(label, pendorong, kontrolKanan);
        return baris;
    }

    private SakelarToggle buatSakelar(boolean aktifAwal, Consumer<Boolean> saatBerubah) {
        StackPane track = new StackPane();
        track.setPrefSize(44, 24);
        track.setMinSize(44, 24);
        track.setMaxSize(44, 24);
        track.setStyle("-fx-cursor: hand;");

        Circle bulatan = new Circle(9, Color.WHITE);
        track.getChildren().add(bulatan);

        SakelarToggle sakelar = new SakelarToggle(track, bulatan, aktifAwal);
        track.setOnMouseClicked(e -> {
            boolean nilaiBaru = !sakelar.aktif;
            sakelar.setAktif(nilaiBaru);
            saatBerubah.accept(nilaiBaru);
        });
        return sakelar;
    }

    private static class SakelarToggle {
        final StackPane wadah;
        final Circle bulatan;
        boolean aktif;

        SakelarToggle(StackPane wadah, Circle bulatan, boolean aktifAwal) {
            this.wadah = wadah;
            this.bulatan = bulatan;
            setAktif(aktifAwal);
        }

        void setAktif(boolean nilai) {
            this.aktif = nilai;
            wadah.setStyle("-fx-background-color: " + (nilai ? "#17AF5C" : "#CBD5E1")
                    + "; -fx-background-radius: 12; -fx-cursor: hand;");
            bulatan.setTranslateX(nilai ? 10 : -10);
        }
    }
}