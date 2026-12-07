package com.cakrana.view;

import com.cakrana.controller.AkunController;
import com.cakrana.controller.KebiasaanController;
import com.cakrana.controller.TabunganController;
import com.cakrana.core.DataManager;
import com.cakrana.core.Pengamat;
import com.cakrana.core.Rupiah;
import com.cakrana.core.Sesi;
import com.cakrana.model.Pengguna;
import com.cakrana.repository.FolderPengguna;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;

import javax.imageio.ImageIO;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class ProfilView extends ScrollPane implements Pengamat {

    private static final Locale LOKAL_ID = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter FORMAT_BERGABUNG = DateTimeFormatter.ofPattern("d MMM yyyy", LOKAL_ID);

    // 5 palet warna pilihan avatar cepat sesuai rancangan
    private static final String[] WARNA_AVATAR = {
            "#14532D", // hijau tua
            "#86EFAC", // hijau mint muda
            "#22C55E", // hijau cerah
            "#16A34A", // hijau sedang
            "#CBD5E1"  // abu-abu lembut
    };

    private final AkunController akunController;
    private final KebiasaanController kebiasaanController;
    private final Runnable aksiSetelahHapusAkun;

    private Path fotoTerpilihBaru;
    private int indeksAvatarTerpilih = -1;

    private final StackPane wadahAvatar;
    private final Label lblNamaKartu;
    private final Label lblUsernameKartu;
    private final Label lblBergabungKartu;
    private final HBox barisPilihanAvatar;
    private final TextField tfNama;
    private final TextField tfUsername;

    private final Label lblKebiasaanAktif;
    private final Label lblStreakTerpanjang;
    private final Label lblTugasSelesai;
    private final Label lblTotalTabungan;

    public ProfilView() {
        this(() -> { });
    }

    public ProfilView(Runnable aksiSetelahHapusAkun) {
        pastikanDataDimuat();
        this.akunController = new AkunController();
        this.kebiasaanController = new KebiasaanController();
        this.aksiSetelahHapusAkun = aksiSetelahHapusAkun;
        DataManager.getInstance().daftarkan(this);

        getStyleClass().add("scroll-transparan");
        setFitToWidth(true);

        VBox areaTengah = new VBox(18);
        areaTengah.setPadding(new Insets(24));

        Label judulHalaman = new Label("Profil");
        judulHalaman.getStyleClass().add("judul-halaman");

        // --- Baris Atas: Kartu Kiri (Identitas & Avatar) + Kartu Kanan (Data Akun & Ubah Password) ---
        HBox barisAtas = new HBox(18);
        barisAtas.setAlignment(Pos.TOP_LEFT);

        // 1. Kartu Kiri: Identitas & Pilihan Avatar
        VBox kartuIdentitas = new VBox(8);
        kartuIdentitas.setPadding(new Insets(24, 20, 22, 20));
        kartuIdentitas.setPrefWidth(245);
        kartuIdentitas.setMinWidth(235);
        kartuIdentitas.setAlignment(Pos.TOP_CENTER);
        kartuIdentitas.getStyleClass().add("kartu");

        wadahAvatar = new StackPane();
        wadahAvatar.setPrefSize(84, 84);
        wadahAvatar.setMinSize(84, 84);
        wadahAvatar.setMaxSize(84, 84);

        lblNamaKartu = new Label("Pengguna");
        lblNamaKartu.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");
        lblNamaKartu.setWrapText(true);
        VBox.setMargin(lblNamaKartu, new Insets(4, 0, 0, 0));

        lblUsernameKartu = new Label("@username");
        lblUsernameKartu.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748B;");

        lblBergabungKartu = new Label("Bergabung -");
        lblBergabungKartu.setStyle("-fx-font-size: 11px; -fx-text-fill: #94A3B8;");

        Button btnUbahFoto = new Button("Ganti foto");
        btnUbahFoto.getStyleClass().add("tombol-sekunder");
        btnUbahFoto.setStyle("-fx-font-size: 12px; -fx-padding: 6 16;");
        btnUbahFoto.setOnAction(e -> pilihFotoBaru());
        VBox.setMargin(btnUbahFoto, new Insets(6, 0, 4, 0));

        Label lblAtauAvatar = new Label("atau pilih avatar");
        lblAtauAvatar.setStyle("-fx-font-size: 11px; -fx-text-fill: #94A3B8;");

        barisPilihanAvatar = new HBox(8);
        barisPilihanAvatar.setAlignment(Pos.CENTER);
        bangunPilihanAvatar();

        kartuIdentitas.getChildren().addAll(
                wadahAvatar,
                lblNamaKartu,
                lblUsernameKartu,
                lblBergabungKartu,
                btnUbahFoto,
                lblAtauAvatar,
                barisPilihanAvatar
        );

        // 2. Kartu Kanan: Satu kartu putih berisi Data akun + Ubah password
        VBox kartuFormUtama = new VBox(16);
        kartuFormUtama.setPadding(new Insets(22, 24, 22, 24));
        kartuFormUtama.getStyleClass().add("kartu");
        HBox.setHgrow(kartuFormUtama, Priority.ALWAYS);

        // Bagian Data akun
        Label judulInfo = new Label("Data akun");
        judulInfo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");

        HBox barisInputAkun = new HBox(14);
        barisInputAkun.setAlignment(Pos.CENTER_LEFT);

        VBox grupNama = new VBox(5);
        HBox.setHgrow(grupNama, Priority.ALWAYS);
        Label lblNama = new Label("Nama tampilan");
        lblNama.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748B;");
        tfNama = new TextField();
        tfNama.getStyleClass().add("input-form");
        grupNama.getChildren().addAll(lblNama, tfNama);

        VBox grupUsername = new VBox(5);
        HBox.setHgrow(grupUsername, Priority.ALWAYS);
        Label lblUsername = new Label("Username");
        lblUsername.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748B;");
        tfUsername = new TextField();
        tfUsername.setEditable(false);
        tfUsername.getStyleClass().add("input-readonly");
        grupUsername.getChildren().addAll(lblUsername, tfUsername);

        barisInputAkun.getChildren().addAll(grupNama, grupUsername);

        Label lblStatusProfil = new Label();
        lblStatusProfil.setVisible(false);
        lblStatusProfil.setManaged(false);

        Button btnSimpanProfil = new Button("Simpan perubahan");
        btnSimpanProfil.getStyleClass().add("tombol-utama");
        btnSimpanProfil.setStyle("-fx-font-size: 13px; -fx-padding: 8 18;");
        btnSimpanProfil.setOnAction(e -> {
            try {
                akunController.ubahProfil(tfNama.getText(), fotoTerpilihBaru);
                fotoTerpilihBaru = null;
                indeksAvatarTerpilih = -1;
                bangunPilihanAvatar();
                muatDataPengguna();
                tampilkanStatus(lblStatusProfil, "Perubahan profil berhasil disimpan.", true);
            } catch (RuntimeException ex) {
                tampilkanStatus(lblStatusProfil, ex.getMessage(), false);
            }
        });

        Separator garisPemisah = new Separator();

        // Bagian Ubah password
        Label judulSandi = new Label("Ubah password");
        judulSandi.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");

        HBox barisInputSandi = new HBox(10);
        barisInputSandi.setAlignment(Pos.CENTER_LEFT);

        PasswordField pfLama = new PasswordField();
        pfLama.setPromptText("Password lama");
        pfLama.getStyleClass().add("input-form");
        HBox.setHgrow(pfLama, Priority.ALWAYS);

        PasswordField pfBaru = new PasswordField();
        pfBaru.setPromptText("Password baru");
        pfBaru.getStyleClass().add("input-form");
        HBox.setHgrow(pfBaru, Priority.ALWAYS);

        PasswordField pfKonfirmasi = new PasswordField();
        pfKonfirmasi.setPromptText("Ulangi password");
        pfKonfirmasi.getStyleClass().add("input-form");
        HBox.setHgrow(pfKonfirmasi, Priority.ALWAYS);

        barisInputSandi.getChildren().addAll(pfLama, pfBaru, pfKonfirmasi);

        Label lblStatusSandi = new Label();
        lblStatusSandi.setVisible(false);
        lblStatusSandi.setManaged(false);

        Button btnGantiSandi = new Button("Perbarui password");
        btnGantiSandi.getStyleClass().add("tombol-utama");
        btnGantiSandi.setStyle("-fx-font-size: 13px; -fx-padding: 8 18;");
        btnGantiSandi.setOnAction(e -> {
            try {
                if (!pfBaru.getText().equals(pfKonfirmasi.getText())) {
                    throw new IllegalArgumentException("Konfirmasi password baru tidak cocok.");
                }
                akunController.ubahPassword(pfLama.getText(), pfBaru.getText());
                pfLama.clear();
                pfBaru.clear();
                pfKonfirmasi.clear();
                tampilkanStatus(lblStatusSandi, "Password berhasil diperbarui.", true);
            } catch (RuntimeException ex) {
                tampilkanStatus(lblStatusSandi, ex.getMessage(), false);
            }
        });

        Region pendorongBawah = new Region();
        HBox.setHgrow(pendorongBawah, Priority.ALWAYS);

        Button btnHapusAkun = new Button("Hapus akun");
        btnHapusAkun.getStyleClass().add("tombol-baris-hapus");
        btnHapusAkun.setOnAction(e -> konfirmasiHapusAkun());

        HBox barisAksiSandi = new HBox(10, btnGantiSandi, pendorongBawah, btnHapusAkun);
        barisAksiSandi.setAlignment(Pos.CENTER_LEFT);

        kartuFormUtama.getChildren().addAll(
                judulInfo,
                barisInputAkun,
                lblStatusProfil,
                btnSimpanProfil,
                garisPemisah,
                judulSandi,
                barisInputSandi,
                lblStatusSandi,
                barisAksiSandi
        );

        barisAtas.getChildren().addAll(kartuIdentitas, kartuFormUtama);

        // --- Baris Bawah: 4 Kartu Statistik Ringkasan ---
        HBox barisStatistik = new HBox(14);

        lblKebiasaanAktif = new Label("0");
        lblKebiasaanAktif.getStyleClass().add("nilai-ringkasan");
        VBox kartuKebiasaan = buatKartuStat("Kebiasaan aktif", lblKebiasaanAktif);

        lblStreakTerpanjang = new Label("0 hari");
        lblStreakTerpanjang.getStyleClass().add("nilai-ringkasan");
        VBox kartuStreak = buatKartuStat("Streak terpanjang", lblStreakTerpanjang);

        lblTugasSelesai = new Label("0");
        lblTugasSelesai.getStyleClass().add("nilai-ringkasan");
        VBox kartuTugas = buatKartuStat("Tugas selesai", lblTugasSelesai);

        lblTotalTabungan = new Label("Rp 0");
        lblTotalTabungan.getStyleClass().add("nilai-ringkasan");
        VBox kartuTabungan = buatKartuStat("Total tabungan", lblTotalTabungan);

        barisStatistik.getChildren().addAll(kartuKebiasaan, kartuStreak, kartuTugas, kartuTabungan);

        areaTengah.getChildren().addAll(judulHalaman, barisAtas, barisStatistik);
        setContent(areaTengah);

        muatDataPengguna();
        muatStatistik();
    }

    private void pastikanDataDimuat() {
        DataManager dm = DataManager.getInstance();
        if (dm.getFolderAktif() == null) {
            FolderPengguna folder = Sesi.getInstance().isAktif()
                    ? Sesi.getInstance().getFolder()
                    : new FolderPengguna("default_user");
            dm.muatUntuk(folder);
        }
    }

    @Override
    public void diperbarui() {
        muatDataPengguna();
        muatStatistik();
    }

    private void bangunPilihanAvatar() {
        barisPilihanAvatar.getChildren().clear();
        for (int i = 0; i < WARNA_AVATAR.length; i++) {
            final int indeks = i;
            String hex = WARNA_AVATAR[i];
            boolean terpilih = (indeks == indeksAvatarTerpilih);

            Region bulatan = new Region();
            bulatan.setPrefSize(18, 18);
            bulatan.setMinSize(18, 18);
            bulatan.setMaxSize(18, 18);
            bulatan.setStyle("-fx-background-color: " + hex + "; -fx-background-radius: 9; -fx-cursor: hand;"
                    + (terpilih ? " -fx-border-color: #0F172A; -fx-border-width: 2; -fx-border-radius: 9;" : ""));
            bulatan.setOnMouseClicked(e -> pilihAvatarWarna(indeks));
            barisPilihanAvatar.getChildren().add(bulatan);
        }
    }

    private void pilihAvatarWarna(int indeks) {
        String inisial = akunController.adaPenggunaAktif() ? akunController.getPengguna().getInisial() : "P";
        String hex = WARNA_AVATAR[indeks];
        try {
            Path tempPng = buatGambarAvatarTemp(hex, inisial);
            fotoTerpilihBaru = tempPng;
            indeksAvatarTerpilih = indeks;
            bangunPilihanAvatar();
            tampilkanAvatarGambar(tempPng.toUri().toString(), inisial);
        } catch (IOException ignored) { }
    }

    private Path buatGambarAvatarTemp(String hexWarna, String inisial) throws IOException {
        int ukuran = 176;
        BufferedImage img = new BufferedImage(ukuran, ukuran, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        java.awt.Color bg = java.awt.Color.decode(hexWarna);
        g.setColor(bg);
        g.fillOval(0, 0, ukuran, ukuran);

        // Gunakan teks gelap untuk warna latar terang (#86EFAC & #CBD5E1), putih untuk warna gelap
        boolean latarTerang = "#86EFAC".equalsIgnoreCase(hexWarna) || "#CBD5E1".equalsIgnoreCase(hexWarna);
        g.setColor(latarTerang ? new java.awt.Color(20, 83, 45) : java.awt.Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 76));

        FontMetrics fm = g.getFontMetrics();
        int x = (ukuran - fm.stringWidth(inisial)) / 2;
        int y = ((ukuran - fm.getHeight()) / 2) + fm.getAscent();
        g.drawString(inisial, x, y);
        g.dispose();

        Path tempFile = Files.createTempFile("cakrana_avatar_", ".png");
        tempFile.toFile().deleteOnExit();
        ImageIO.write(img, "png", tempFile.toFile());
        return tempFile;
    }

    private void muatDataPengguna() {
        if (!akunController.adaPenggunaAktif()) {
            lblNamaKartu.setText("Pengguna");
            lblUsernameKartu.setText("@pengguna");
            lblBergabungKartu.setText("Bergabung -");
            tfNama.setText("Pengguna");
            tfUsername.setText("-");
            tampilkanAvatarInisial("P");
            return;
        }
        Pengguna p = akunController.getPengguna();
        lblNamaKartu.setText(p.getNama());
        lblUsernameKartu.setText("@" + p.getUsername());
        lblBergabungKartu.setText("Bergabung " + ambilTanggalBergabung());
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

    private void muatStatistik() {
        LocalDate hariIni = LocalDate.now();

        int jumlahAktif = kebiasaanController.getDaftarKebiasaanAktif().size();
        lblKebiasaanAktif.setText(String.valueOf(jumlahAktif));

        int streakTertinggi = kebiasaanController.getDaftarKebiasaanAktif().stream()
                .mapToInt(k -> kebiasaanController.getStreak(k, hariIni))
                .max()
                .orElse(0);
        lblStreakTerpanjang.setText(streakTertinggi + " hari");

        lblTugasSelesai.setText(String.valueOf(hitungTugasSelesai()));

        FolderPengguna folder = getFolderPenggunaAktif();
        long saldo = TabunganController.untuk(folder).getSaldo();
        lblTotalTabungan.setText(Rupiah.format(saldo));
    }

    private FolderPengguna getFolderPenggunaAktif() {
        if (Sesi.getInstance().isAktif()) {
            return Sesi.getInstance().getFolder();
        }
        if (DataManager.getInstance().getFolderAktif() != null) {
            return DataManager.getInstance().getFolderAktif();
        }
        return new FolderPengguna("default_user");
    }

    private String ambilTanggalBergabung() {
        try {
            Path folderUser = getFolderPenggunaAktif().filePengaturan().getParent();
            if (folderUser != null && Files.exists(folderUser)) {
                BasicFileAttributes attr = Files.readAttributes(folderUser, BasicFileAttributes.class);
                LocalDate tgl = attr.creationTime().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                return tgl.format(FORMAT_BERGABUNG);
            }
        } catch (IOException ignored) { }
        return LocalDate.now().format(FORMAT_BERGABUNG);
    }

    private long hitungTugasSelesai() {
        try {
            Path folderUser = getFolderPenggunaAktif().filePengaturan().getParent();
            if (folderUser != null) {
                Path fileAgenda = folderUser.resolve("agenda.csv");
                if (Files.exists(fileAgenda)) {
                    List<String> baris = Files.readAllLines(fileAgenda);
                    return baris.stream()
                            .filter(b -> !b.isBlank() && b.toUpperCase().contains("TUGAS"))
                            .filter(b -> b.toLowerCase().endsWith(",true") || b.toLowerCase().contains(",true,"))
                            .count();
                }
            }
        } catch (IOException ignored) { }
        return 0;
    }

    private void pilihFotoBaru() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Pilih Foto Profil");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Berkas Gambar", "*.png", "*.jpg", "*.jpeg")
        );
        File file = chooser.showOpenDialog(getScene() != null ? getScene().getWindow() : null);
        if (file != null) {
            fotoTerpilihBaru = file.toPath();
            indeksAvatarTerpilih = -1;
            bangunPilihanAvatar();
            String inisial = akunController.adaPenggunaAktif() ? akunController.getPengguna().getInisial() : "P";
            tampilkanAvatarGambar(fotoTerpilihBaru.toUri().toString(), inisial);
        }
    }

    private void tampilkanAvatarInisial(String inisial) {
        wadahAvatar.getChildren().clear();
        wadahAvatar.setStyle("-fx-background-color: #DCFCE7; -fx-background-radius: 42; "
                + "-fx-border-color: #17AF5C; -fx-border-width: 2.5; -fx-border-radius: 42;");
        Label lbl = new Label(inisial);
        lbl.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #14532D;");
        wadahAvatar.getChildren().add(lbl);
    }

    private void tampilkanAvatarGambar(String uri, String inisialCadangan) {
        try {
            Image img = new Image(uri, 80, 80, false, true);
            if (img.isError()) {
                tampilkanAvatarInisial(inisialCadangan);
                return;
            }
            wadahAvatar.setStyle("-fx-background-color: transparent; -fx-background-radius: 42; "
                    + "-fx-border-color: #17AF5C; -fx-border-width: 2.5; -fx-border-radius: 42;");
            ImageView iv = new ImageView(img);
            iv.setFitWidth(78);
            iv.setFitHeight(78);
            iv.setClip(new Circle(39, 39, 39));
            wadahAvatar.getChildren().clear();
            wadahAvatar.getChildren().add(iv);
        } catch (RuntimeException e) {
            tampilkanAvatarInisial(inisialCadangan);
        }
    }

    private VBox buatKartuStat(String judul, Label nilai) {
        VBox kartu = new VBox(6);
        kartu.setPadding(new Insets(16, 18, 16, 18));
        kartu.getStyleClass().add("kartu");
        HBox.setHgrow(kartu, Priority.ALWAYS);

        Label lblJudul = new Label(judul);
        lblJudul.getStyleClass().add("label-redup");

        kartu.getChildren().addAll(lblJudul, nilai);
        return kartu;
    }

    private void konfirmasiHapusAkun() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Konfirmasi Hapus Akun");
        dialog.setHeaderText("Masukkan kata sandi akun untuk menghapus permanen:");
        dialog.setContentText("Kata sandi:");

        Optional<String> hasil = dialog.showAndWait();
        if (hasil.isPresent()) {
            try {
                akunController.hapusAkun(hasil.get());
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