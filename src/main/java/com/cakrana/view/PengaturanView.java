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
import javafx.stage.DirectoryChooser;

import java.io.File;
import java.time.LocalTime;
import java.util.Optional;

public class PengaturanView extends ScrollPane {

    private final PengaturanController controller;

    public PengaturanView() {
        FolderPengguna folder = Sesi.getInstance().isAktif()
                ? Sesi.getInstance().getFolder()
                : (DataManager.getInstance().getFolderAktif() != null
                ? DataManager.getInstance().getFolderAktif()
                : new FolderPengguna("default_user"));
        folder.buat();
        this.controller = new PengaturanController(folder); // penghubung logika ke PengaturanController

        getStyleClass().add("scroll-transparan");
        setFitToWidth(true);

        VBox areaTengah = new VBox(20);
        areaTengah.setPadding(new Insets(24));

        Label judulHalaman = new Label("Pengaturan");
        judulHalaman.getStyleClass().add("judul-halaman");

        PengaturanPengingat pengingat = controller.getPengingat();

        // --- Kartu pengaturan pengingat & sistem ---
        VBox kartuPengingat = new VBox(16);
        kartuPengingat.setPadding(new Insets(24));
        kartuPengingat.getStyleClass().add("kartu");

        Label judulPengingat = new Label("Pengingat & Notifikasi");
        judulPengingat.getStyleClass().add("judul-kartu");

        CheckBox cekAktif = new CheckBox("Aktifkan pengingat aplikasi");
        cekAktif.setStyle("-fx-text-fill: #1E293B; -fx-font-weight: bold;");
        cekAktif.setSelected(pengingat.isAktif());

        CheckBox cekBunyi = new CheckBox("Bunyikan suara saat pengingat muncul");
        cekBunyi.setStyle("-fx-text-fill: #1E293B; -fx-font-weight: bold;");
        cekBunyi.setSelected(pengingat.isBunyi());

        CheckBox cekStartWindows = new CheckBox("Jalankan Cakrana otomatis saat Windows menyala");
        cekStartWindows.setStyle("-fx-text-fill: #1E293B; -fx-font-weight: bold;");
        cekStartWindows.setSelected(controller.getPengaturan().isStartWithWindows());
        cekStartWindows.setOnAction(e -> controller.setStartWithWindows(cekStartWindows.isSelected()));

        // Pemilih jam pagi bawaan
        ComboBox<String> cbJamPagi = new ComboBox<>();
        for (int j = 0; j < 24; j++) cbJamPagi.getItems().add(String.format("%02d", j));
        cbJamPagi.setValue(String.format("%02d", pengingat.getJamPagiBawaan().getHour()));
        cbJamPagi.setPrefWidth(82);
        cbJamPagi.setMinWidth(82);
        cbJamPagi.getStyleClass().add("input-form");

        ComboBox<String> cbMenitPagi = new ComboBox<>();
        for (int m = 0; m < 60; m++) cbMenitPagi.getItems().add(String.format("%02d", m));
        cbMenitPagi.setValue(String.format("%02d", pengingat.getJamPagiBawaan().getMinute()));
        cbMenitPagi.setPrefWidth(82);
        cbMenitPagi.setMinWidth(82);
        cbMenitPagi.getStyleClass().add("input-form");

        HBox barisJamPagi = new HBox(10);
        barisJamPagi.setAlignment(Pos.CENTER_LEFT);
        Label lblJamPagi = new Label("Jam pagi bawaan (jadwal seharian / H-1):");
        lblJamPagi.setStyle("-fx-text-fill: #1E293B;");
        Region pendorongJam = new Region();
        HBox.setHgrow(pendorongJam, Priority.ALWAYS);
        barisJamPagi.getChildren().addAll(lblJamPagi, pendorongJam, cbJamPagi, new Label(":"), cbMenitPagi);

        // Pilihan pola bawaan tugas baru
        ComboBox<String> cbPolaTugas = new ComboBox<>();
        cbPolaTugas.getItems().addAll(
                PengaturanPengingat.TANPA,
                PengaturanPengingat.SEKALI,
                PengaturanPengingat.BEBERAPA,
                PengaturanPengingat.SETIAP_HARI
        );
        cbPolaTugas.setValue(pengingat.getPolaBawaanTugas());
        cbPolaTugas.getStyleClass().add("input-form");

        HBox barisPolaTugas = new HBox(10);
        barisPolaTugas.setAlignment(Pos.CENTER_LEFT);
        Label lblPolaTugas = new Label("Pola pengingat bawaan tugas baru:");
        lblPolaTugas.setStyle("-fx-text-fill: #1E293B;");
        Region pendorongPola = new Region();
        HBox.setHgrow(pendorongPola, Priority.ALWAYS);
        barisPolaTugas.getChildren().addAll(lblPolaTugas, pendorongPola, cbPolaTugas);

        Label lblStatusPengingat = new Label();
        lblStatusPengingat.setVisible(false);
        lblStatusPengingat.setManaged(false);

        Button btnUjiNotifikasi = new Button("Uji Notifikasi");
        btnUjiNotifikasi.getStyleClass().add("tombol-sekunder");
        btnUjiNotifikasi.setOnAction(e -> {
            if (cekBunyi.isSelected()) {
                NotifikasiSistem.bunyi();
            }
            NotifikasiSistem.tampilkan("Cakrana", "Uji coba notifikasi pengingat berhasil.");
            Alert dialogUji = new Alert(Alert.AlertType.INFORMATION);
            dialogUji.setTitle("Pengingat Cakrana");
            dialogUji.setHeaderText("Uji Coba Notifikasi");
            dialogUji.setContentText("Suara dan notifikasi sistem aktif sesuai pengaturanmu.");
            dialogUji.show();
        });

        Button btnSimpanPengingat = new Button("Simpan Pengaturan");
        btnSimpanPengingat.getStyleClass().add("tombol-utama");
        btnSimpanPengingat.setOnAction(e -> {
            try {
                LocalTime jamBaru = LocalTime.of(
                        Integer.parseInt(cbJamPagi.getValue()),
                        Integer.parseInt(cbMenitPagi.getValue())
                );
                controller.ubahPengingat(
                        cekAktif.isSelected(),
                        cekBunyi.isSelected(),
                        jamBaru,
                        cbPolaTugas.getValue()
                ); // menyimpan pengaturan pengingat ke CSV
                controller.setStartWithWindows(cekStartWindows.isSelected());

                DataManager.getInstance().getPengaturanPengingat().setAktif(cekAktif.isSelected());
                DataManager.getInstance().getPengaturanPengingat().setBunyi(cekBunyi.isSelected());
                DataManager.getInstance().getPengaturanPengingat().setJamPagiBawaan(jamBaru);
                DataManager.getInstance().getPengaturanPengingat().setPolaBawaanTugas(cbPolaTugas.getValue());

                lblStatusPengingat.setText("Pengaturan pengingat berhasil disimpan.");
                lblStatusPengingat.setStyle("-fx-text-fill: #15803D; -fx-font-weight: bold;");
                lblStatusPengingat.setVisible(true);
                lblStatusPengingat.setManaged(true);
            } catch (RuntimeException ex) {
                lblStatusPengingat.setText(ex.getMessage());
                lblStatusPengingat.setStyle("-fx-text-fill: #DC2626;");
                lblStatusPengingat.setVisible(true);
                lblStatusPengingat.setManaged(true);
            }
        });

        HBox barisSimpan = new HBox(10, btnUjiNotifikasi, btnSimpanPengingat);
        barisSimpan.setAlignment(Pos.CENTER_RIGHT);

        kartuPengingat.getChildren().addAll(
                judulPengingat,
                cekAktif,
                cekBunyi,
                cekStartWindows,
                barisJamPagi,
                barisPolaTugas,
                lblStatusPengingat,
                barisSimpan
        );

        // --- Kartu pengelolaan data ---
        VBox kartuData = new VBox(14);
        kartuData.setPadding(new Insets(24));
        kartuData.getStyleClass().add("kartu");

        Label judulData = new Label("Data & Cadangan");
        judulData.getStyleClass().add("judul-kartu");

        HBox barisEkspor = new HBox(12);
        barisEkspor.setAlignment(Pos.CENTER_LEFT);
        Label ketEkspor = new Label("Salin semua berkas data CSV akun ini ke folder pilihanmu.");
        ketEkspor.getStyleClass().add("label-redup");
        Region pendorongEkspor = new Region();
        HBox.setHgrow(pendorongEkspor, Priority.ALWAYS);

        Button btnEkspor = new Button("Ekspor Data CSV");
        btnEkspor.getStyleClass().add("tombol-sekunder");
        btnEkspor.setOnAction(e -> {
            DirectoryChooser chooser = new DirectoryChooser(); // dialog pemilih folder tujuan ekspor
            chooser.setTitle("Pilih Folder Tujuan Ekspor");
            File folderTujuan = chooser.showDialog(getScene() != null ? getScene().getWindow() : null);
            if (folderTujuan != null) {
                int jumlah = controller.eksporData(folderTujuan.toPath());
                Alert info = new Alert(Alert.AlertType.INFORMATION,
                        "Berhasil mengekspor " + jumlah + " berkas CSV ke:\n" + folderTujuan.getAbsolutePath());
                info.showAndWait();
            }
        });
        barisEkspor.getChildren().addAll(ketEkspor, pendorongEkspor, btnEkspor);

        Separator pemisah = new Separator();

        HBox barisReset = new HBox(12);
        barisReset.setAlignment(Pos.CENTER_LEFT);
        Label ketReset = new Label("Hapus semua isi kebiasaan, agenda, dan tabungan (akun tetap ada).");
        ketReset.getStyleClass().add("label-redup");
        Region pendorongReset = new Region();
        HBox.setHgrow(pendorongReset, Priority.ALWAYS);

        Button btnReset = new Button("Hapus Semua Data");
        btnReset.getStyleClass().add("tombol-bahaya");
        btnReset.setOnAction(e -> {
            Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION);
            konfirmasi.setTitle("Hapus Semua Data");
            konfirmasi.setHeaderText("Kosongkan seluruh data aktivitas akun ini?");
            konfirmasi.setContentText("Tindakan ini tidak dapat dibatalkan.");
            Optional<ButtonType> hasil = konfirmasi.showAndWait();
            if (hasil.isPresent() && hasil.get() == ButtonType.OK) {
                int terhapus = controller.hapusSemuaData(); // menghapus seluruh isi CSV pengguna
                cekAktif.setSelected(true);
                cekBunyi.setSelected(true);
                cekStartWindows.setSelected(false);
                cbJamPagi.setValue("07");
                cbMenitPagi.setValue("00");
                cbPolaTugas.setValue(PengaturanPengingat.TANPA);

                Alert info = new Alert(Alert.AlertType.INFORMATION,
                        "Selesai. " + terhapus + " berkas data telah dikosongkan.");
                info.showAndWait();
            }
        });
        barisReset.getChildren().addAll(ketReset, pendorongReset, btnReset);

        kartuData.getChildren().addAll(judulData, barisEkspor, pemisah, barisReset);

        areaTengah.getChildren().addAll(judulHalaman, kartuPengingat, kartuData);
        setContent(areaTengah);
    }
}