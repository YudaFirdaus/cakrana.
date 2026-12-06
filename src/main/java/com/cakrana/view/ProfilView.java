package com.cakrana.view;

import com.cakrana.controller.AkunController;
import com.cakrana.model.Pengguna;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;

import java.io.File;
import java.nio.file.Path;
import java.util.Optional;

public class ProfilView extends ScrollPane {

    private final AkunController akunController;
    private final Runnable aksiSetelahHapusAkun;

    private Path fotoTerpilihBaru;
    private final StackPane wadahAvatar;
    private final TextField tfNama;
    private final TextField tfUsername;

    public ProfilView() {
        this(() -> { });
    }

    public ProfilView(Runnable aksiSetelahHapusAkun) {
        this.akunController = new AkunController(); // penghubung logika akun ke AkunController
        this.aksiSetelahHapusAkun = aksiSetelahHapusAkun;

        getStyleClass().add("scroll-transparan");
        setFitToWidth(true);

        VBox areaTengah = new VBox(20);
        areaTengah.setPadding(new Insets(24));

        Label judulHalaman = new Label("Profil");
        judulHalaman.getStyleClass().add("judul-halaman");

        // --- Kartu informasi akun ---
        VBox kartuProfil = new VBox(16);
        kartuProfil.setPadding(new Insets(24));
        kartuProfil.getStyleClass().add("kartu");

        HBox barisAvatar = new HBox(16);
        barisAvatar.setAlignment(Pos.CENTER_LEFT);

        wadahAvatar = new StackPane();
        wadahAvatar.setPrefSize(68, 68);
        wadahAvatar.setMinSize(68, 68);
        wadahAvatar.setMaxSize(68, 68);

        Button btnUbahFoto = new Button("Ubah Foto");
        btnUbahFoto.getStyleClass().add("tombol-sekunder");
        btnUbahFoto.setOnAction(e -> pilihFotoBaru()); // membuka dialog pilih berkas gambar

        barisAvatar.getChildren().addAll(wadahAvatar, btnUbahFoto);

        Label lblNama = new Label("Nama tampilan");
        lblNama.setStyle("-fx-font-weight: bold; -fx-text-fill: #1E293B;");
        tfNama = new TextField();
        tfNama.getStyleClass().add("input-form");

        Label lblUsername = new Label("Username");
        lblUsername.setStyle("-fx-font-weight: bold; -fx-text-fill: #1E293B;");
        tfUsername = new TextField();
        tfUsername.setEditable(false);
        tfUsername.getStyleClass().add("input-readonly");

        Label lblStatusProfil = new Label();
        lblStatusProfil.setVisible(false);
        lblStatusProfil.setManaged(false);

        Button btnSimpanProfil = new Button("Simpan Perubahan");
        btnSimpanProfil.getStyleClass().add("tombol-utama");
        btnSimpanProfil.setOnAction(e -> {
            try {
                akunController.ubahProfil(tfNama.getText(), fotoTerpilihBaru); // menyimpan nama dan foto profil baru
                fotoTerpilihBaru = null;
                muatDataPengguna();
                tampilkanStatus(lblStatusProfil, "Perubahan profil berhasil disimpan.", true);
            } catch (RuntimeException ex) {
                tampilkanStatus(lblStatusProfil, ex.getMessage(), false);
            }
        });

        HBox barisSimpanProfil = new HBox(btnSimpanProfil);
        barisSimpanProfil.setAlignment(Pos.CENTER_RIGHT);

        kartuProfil.getChildren().addAll(
                barisAvatar,
                lblNama, tfNama,
                lblUsername, tfUsername,
                lblStatusProfil,
                barisSimpanProfil
        );

        // --- Kartu ganti kata sandi ---
        VBox kartuSandi = new VBox(14);
        kartuSandi.setPadding(new Insets(24));
        kartuSandi.getStyleClass().add("kartu");

        Label judulSandi = new Label("Ganti Kata Sandi");
        judulSandi.getStyleClass().add("judul-kartu");

        PasswordField pfLama = new PasswordField(); // kotak input password tersembunyi
        pfLama.setPromptText("Kata sandi lama");
        pfLama.getStyleClass().add("input-form");

        PasswordField pfBaru = new PasswordField();
        pfBaru.setPromptText("Kata sandi baru");
        pfBaru.getStyleClass().add("input-form");

        PasswordField pfKonfirmasi = new PasswordField();
        pfKonfirmasi.setPromptText("Ulangi kata sandi baru");
        pfKonfirmasi.getStyleClass().add("input-form");

        Label lblStatusSandi = new Label();
        lblStatusSandi.setVisible(false);
        lblStatusSandi.setManaged(false);

        Button btnGantiSandi = new Button("Perbarui Kata Sandi");
        btnGantiSandi.getStyleClass().add("tombol-utama");
        btnGantiSandi.setOnAction(e -> {
            try {
                if (!pfBaru.getText().equals(pfKonfirmasi.getText())) {
                    throw new IllegalArgumentException("Konfirmasi kata sandi baru tidak cocok.");
                }
                akunController.ubahPassword(pfLama.getText(), pfBaru.getText()); // memvalidasi dan mengubah hash password
                pfLama.clear();
                pfBaru.clear();
                pfKonfirmasi.clear();
                tampilkanStatus(lblStatusSandi, "Kata sandi berhasil diperbarui.", true);
            } catch (RuntimeException ex) {
                tampilkanStatus(lblStatusSandi, ex.getMessage(), false);
            }
        });

        HBox barisSandi = new HBox(btnGantiSandi);
        barisSandi.setAlignment(Pos.CENTER_RIGHT);

        kartuSandi.getChildren().addAll(
                judulSandi,
                pfLama, pfBaru, pfKonfirmasi,
                lblStatusSandi,
                barisSandi
        );

        // --- Kartu zona berbahaya (hapus akun) ---
        VBox kartuHapus = new VBox(12);
        kartuHapus.setPadding(new Insets(24));
        kartuHapus.getStyleClass().add("kartu");

        Label judulHapus = new Label("Hapus Akun");
        judulHapus.getStyleClass().add("judul-kartu");
        Label ketHapus = new Label("Seluruh data kebiasaan, agenda, tabungan, dan akun ini akan dihapus permanen.");
        ketHapus.getStyleClass().add("label-redup");

        Button btnHapusAkun = new Button("Hapus Akun Ini");
        btnHapusAkun.getStyleClass().add("tombol-bahaya");
        btnHapusAkun.setOnAction(e -> konfirmasiHapusAkun());

        kartuHapus.getChildren().addAll(judulHapus, ketHapus, btnHapusAkun);

        areaTengah.getChildren().addAll(judulHalaman, kartuProfil, kartuSandi, kartuHapus);
        setContent(areaTengah);

        muatDataPengguna();
    }

    private void muatDataPengguna() {
        if (!akunController.adaPenggunaAktif()) {
            tfNama.setText("Pengguna");
            tfUsername.setText("-");
            tampilkanAvatarInisial("P");
            return;
        }
        Pengguna p = akunController.getPengguna();
        tfNama.setText(p.getNama());
        tfUsername.setText(p.getUsername());

        if (fotoTerpilihBaru != null) {
            tampilkanAvatarGambar(fotoTerpilihBaru.toUri().toString(), p.getInisial());
        } else if (p.punyaFoto()) {
            tampilkanAvatarGambar(Path.of(p.getPathFoto()).toUri().toString(), p.getInisial());
        } else {
            tampilkanAvatarInisial(p.getInisial());
        }
    }

    private void pilihFotoBaru() {
        FileChooser chooser = new FileChooser(); // dialog pemilih berkas gambar
        chooser.setTitle("Pilih Foto Profil");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Berkas Gambar", "*.png", "*.jpg", "*.jpeg")
        );
        File file = chooser.showOpenDialog(getScene() != null ? getScene().getWindow() : null);
        if (file != null) {
            fotoTerpilihBaru = file.toPath();
            String inisial = akunController.adaPenggunaAktif() ? akunController.getPengguna().getInisial() : "P";
            tampilkanAvatarGambar(fotoTerpilihBaru.toUri().toString(), inisial);
        }
    }

    private void tampilkanAvatarInisial(String inisial) {
        wadahAvatar.getChildren().clear();
        wadahAvatar.setStyle("-fx-background-color: #DCFCE7; -fx-background-radius: 34;");
        Label lbl = new Label(inisial);
        lbl.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #15803D;");
        wadahAvatar.getChildren().add(lbl);
    }

    private void tampilkanAvatarGambar(String uri, String inisialCadangan) {
        try {
            Image img = new Image(uri, 68, 68, false, true);
            if (img.isError()) {
                tampilkanAvatarInisial(inisialCadangan);
                return;
            }
            ImageView iv = new ImageView(img);
            iv.setFitWidth(68);
            iv.setFitHeight(68);
            iv.setClip(new Circle(34, 34, 34));
            wadahAvatar.getChildren().clear();
            wadahAvatar.getChildren().add(iv);
        } catch (RuntimeException e) {
            tampilkanAvatarInisial(inisialCadangan);
        }
    }

    private void konfirmasiHapusAkun() {
        TextInputDialog dialog = new TextInputDialog(); // dialog meminta konfirmasi password
        dialog.setTitle("Konfirmasi Hapus Akun");
        dialog.setHeaderText("Masukkan kata sandi akun untuk menghapus permanen:");
        dialog.setContentText("Kata sandi:");

        Optional<String> hasil = dialog.showAndWait();
        if (hasil.isPresent()) {
            try {
                akunController.hapusAkun(hasil.get()); // menghapus akun beserta seluruh CSV miliknya
                aksiSetelahHapusAkun.run();
            } catch (RuntimeException ex) {
                Alert gagal = new Alert(Alert.AlertType.ERROR, ex.getMessage());
                gagal.showAndWait();
            }
        }
    }

    private void tampilkanStatus(Label label, String pesan, boolean sukses) {
        label.setText(pesan);
        label.setStyle(sukses
                ? "-fx-text-fill: #15803D; -fx-font-size: 13px; -fx-font-weight: bold;"
                : "-fx-text-fill: #DC2626; -fx-font-size: 13px;");
        label.setVisible(true);
        label.setManaged(true);
    }
}