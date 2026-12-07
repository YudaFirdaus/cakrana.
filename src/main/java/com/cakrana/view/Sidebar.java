package com.cakrana.view;

import com.cakrana.core.Sesi;
import com.cakrana.core.DataManager;
import com.cakrana.core.Pengamat;
import com.cakrana.model.Pengguna;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

public class Sidebar extends VBox implements Pengamat {

    private final Map<String, Button> daftarTombol = new LinkedHashMap<>();
    private final Map<String, SVGPath> daftarIkon = new LinkedHashMap<>();
    private final Consumer<String> aksiPilihMenu;

    private final Button tombolProfil;
    private final StackPane wadahAvatar;
    private final Label lblNamaPengguna;
    private final Label lblSubProfil;

    public Sidebar(Consumer<String> aksiPilihMenu, Runnable aksiKeluar) {
        this.aksiPilihMenu = aksiPilihMenu;
        DataManager.getInstance().daftarkan(this);

        getStyleClass().add("sidebar");
        setSpacing(8);
        setPrefWidth(250);
        setPadding(new Insets(24, 16, 24, 16));

        Label judul = new Label("Cakrana");
        judul.getStyleClass().add("judul-aplikasi");

        HBox headerBrand = new HBox(10,
                SplashVIew.buatLogo("/images/logo.png", 34),
                judul
        );
        headerBrand.setAlignment(Pos.CENTER_LEFT);
        VBox.setMargin(headerBrand, new Insets(0, 0, 14, 4));

        Button beranda = buatTombolMenu("Beranda", "Beranda",
                "M3 10.5L12 3l9 7.5V20a1 1 0 0 1-1 1h-5v-6H9v6H4a1 1 0 0 1-1-1v-9.5z");
        Button kebiasaan = buatTombolMenu("Kebiasaan", "Kebiasaan",
                "M13 2L4 14h7l-1 8 9-12h-7l1-8z");
        Button agenda = buatTombolMenu("Agenda", "Agenda",
                "M7 2v2H5a2 2 0 0 0-2 2v13a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V6a2 2 0 0 0-2-2h-2V2h-2v2H9V2H7zm12 7H5v10h14V9z");
        Button tabungan = buatTombolMenu("Tabungan", "Tabungan",
                "M3 6a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2v2h-5a3 3 0 0 0 0 6h5v2a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V6zm13 4a1 1 0 1 0 0 4h5v-4h-5z");

        Region pendorong = new Region();
        VBox.setVgrow(pendorong, Priority.ALWAYS);

        Separator garisPemisah = new Separator();
        VBox.setMargin(garisPemisah, new Insets(8, 0, 8, 0));

        // --- Blok pengguna (Avatar bulat + Nama + sublabel Profil) ---
        wadahAvatar = new StackPane();
        wadahAvatar.setPrefSize(34, 34);
        wadahAvatar.setMinSize(34, 34);
        wadahAvatar.setMaxSize(34, 34);

        lblNamaPengguna = new Label("Yuda");
        lblNamaPengguna.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");

        lblSubProfil = new Label("Profil");
        lblSubProfil.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748B;");

        VBox teksProfil = new VBox(1, lblNamaPengguna, lblSubProfil);
        teksProfil.setAlignment(Pos.CENTER_LEFT);

        HBox isiTombolProfil = new HBox(10, wadahAvatar, teksProfil);
        isiTombolProfil.setAlignment(Pos.CENTER_LEFT);

        tombolProfil = new Button();
        tombolProfil.setGraphic(isiTombolProfil);
        tombolProfil.setMaxWidth(Double.MAX_VALUE);
        tombolProfil.getStyleClass().add("tombol-menu");
        tombolProfil.setOnAction(e -> aksiPilihMenu.accept("Profil"));
        daftarTombol.put("Profil", tombolProfil);

        perbaruiNamaPengguna();

        Button pengaturan = buatTombolMenu("Pengaturan", "Pengaturan",
                "M12 8a4 4 0 1 0 0 8 4 4 0 0 0 0-8zm8.94 3a7.96 7.96 0 0 0-.62-1.5l1.42-1.42-1.41-1.41-1.42 1.42A7.96 7.96 0 0 0 17.4 7.5V5.5h-2v2a7.96 7.96 0 0 0-1.5.62L12.48 6.7l-1.41 1.41 1.42 1.42c-.27.47-.48.97-.62 1.5h-2v2h2c.14.53.35 1.03.62 1.5l-1.42 1.42 1.41 1.41 1.42-1.42c.47.27.97.48 1.5.62v2h2v-2c.53-.14 1.03-.35 1.5-.62l1.42 1.42 1.41-1.41-1.42-1.42c.27-.47.48-.97.62-1.5h2v-2h-2z");

        Node ikonKeluar = buatIkonSvg("M10 3H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h5v-2H5V5h5V3zm7.59 4.59L16.17 9l2.12 2H9v2h9.29l-2.12 2 1.42 1.41L22 12l-4.41-4.41z",
                Color.web("#DC2626"));
        Button keluar = new Button("Keluar", ikonKeluar);
        keluar.setGraphicTextGap(10);
        keluar.setMaxWidth(Double.MAX_VALUE);
        keluar.getStyleClass().add("tombol-keluar");
        keluar.setOnAction(e -> aksiKeluar.run());

        getChildren().addAll(
                headerBrand,
                beranda, kebiasaan, agenda, tabungan,
                pendorong, garisPemisah,
                tombolProfil, pengaturan, keluar
        );
    }

    @Override
    public void diperbarui() {
        perbaruiNamaPengguna();
    }

    public void perbaruiNamaPengguna() {
        if (!Sesi.getInstance().isAktif()) {
            lblNamaPengguna.setText("Pengguna");
            tampilkanAvatarInisial("P");
            return;
        }
        Pengguna p = Sesi.getInstance().getPengguna();
        lblNamaPengguna.setText(p.getNama());

        if (p.punyaFoto()) {
            try {
                Image img = new Image(Path.of(p.getPathFoto()).toUri().toString(), 34, 34, false, true);
                if (!img.isError()) {
                    ImageView iv = new ImageView(img);
                    iv.setFitWidth(34);
                    iv.setFitHeight(34);
                    iv.setClip(new Circle(17, 17, 17));
                    wadahAvatar.getChildren().setAll(iv);
                    return;
                }
            } catch (RuntimeException ignored) { }
        }
        tampilkanAvatarInisial(p.getInisial());
    }

    private void tampilkanAvatarInisial(String inisial) {
        wadahAvatar.setStyle("-fx-background-color: #17AF5C; -fx-background-radius: 17;");
        Label lbl = new Label(inisial);
        lbl.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: white;");
        wadahAvatar.getChildren().setAll(lbl);
    }

    private Button buatTombolMenu(String teksTampil, String namaHalaman, String dataSvg) {
        SVGPath ikon = buatIkonSvg(dataSvg, Color.web("#334155"));
        Button tombol = new Button(teksTampil, ikon);
        tombol.setGraphicTextGap(12);
        tombol.setMaxWidth(Double.MAX_VALUE);
        tombol.getStyleClass().add("tombol-menu");
        tombol.setOnAction(e -> aksiPilihMenu.accept(namaHalaman));

        daftarTombol.put(namaHalaman, tombol);
        daftarIkon.put(namaHalaman, ikon);
        return tombol;
    }

    private SVGPath buatIkonSvg(String pathData, Color warna) {
        SVGPath svg = new SVGPath();
        svg.setContent(pathData);
        svg.setFill(warna);
        svg.setScaleX(0.8);
        svg.setScaleY(0.8);
        return svg;
    }

    public void tandaiMenuAktif(String namaHalaman) {
        perbaruiNamaPengguna();
        for (Map.Entry<String, Button> item : daftarTombol.entrySet()) {
            String kunci = item.getKey();
            Button tombol = item.getValue();
            boolean aktif = kunci.equals(namaHalaman);

            tombol.getStyleClass().remove("tombol-menu-aktif");
            if (aktif) {
                tombol.getStyleClass().add("tombol-menu-aktif");
            }

            SVGPath ikon = daftarIkon.get(kunci);
            if (ikon != null) {
                ikon.setFill(aktif ? Color.WHITE : Color.web("#334155"));
            }

            if ("Profil".equals(kunci)) {
                lblNamaPengguna.setStyle(aktif
                        ? "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: white;"
                        : "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");
                lblSubProfil.setStyle(aktif
                        ? "-fx-font-size: 11px; -fx-text-fill: rgba(255, 255, 255, 0.9);"
                        : "-fx-font-size: 11px; -fx-text-fill: #64748B;");
            }
        }
    }
}