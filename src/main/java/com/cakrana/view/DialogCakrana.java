package com.cakrana.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;

import java.net.URL;
import java.util.concurrent.atomic.AtomicBoolean;

public final class DialogCakrana {

    public enum Jenis {
        INFO("#2563EB", "#DBEAFE", "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-6h2v6zm0-8h-2V7h2v2z"),
        SUKSES("#16A34A", "#DCFCE7", "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"),
        PERINGATAN("#D97706", "#FEF3C7", "M1 21h22L12 2 1 21zm12-3h-2v-2h2v2zm0-4h-2v-4h2v4z"),
        BAHAYA("#DC2626", "#FEE2E2", "M12 2C6.47 2 2 6.47 2 12s4.47 10 10 10 10-4.47 10-10S17.53 2 12 2zm5 13.59L15.59 17 12 13.41 8.41 17 7 15.59 10.59 12 7 8.41 8.41 7 12 10.59 15.59 7 17 8.41 13.41 12 17 15.59z");

        final String warnaUtama;
        final String warnaLatar;
        final String ikonSvg;

        Jenis(String warnaUtama, String warnaLatar, String ikonSvg) {
            this.warnaUtama = warnaUtama;
            this.warnaLatar = warnaLatar;
            this.ikonSvg = ikonSvg;
        }
    }

    private DialogCakrana() { }

    public static void info(Window pemilik, String judul, String pesan) {
        tampilkan(pemilik, Jenis.INFO, judul, pesan, "Mengerti", null, false);
    }

    public static void sukses(Window pemilik, String judul, String pesan) {
        tampilkan(pemilik, Jenis.SUKSES, judul, pesan, "Selesai", null, false);
    }

    public static void peringatan(Window pemilik, String judul, String pesan) {
        tampilkan(pemilik, Jenis.PERINGATAN, judul, pesan, "Tutup", null, false);
    }

    public static boolean konfirmasi(Window pemilik, String judul, String pesan, String teksYa, String teksBatal) {
        return tampilkan(pemilik, Jenis.PERINGATAN, judul, pesan, teksYa, teksBatal, false);
    }

    public static boolean konfirmasiBahaya(Window pemilik, String judul, String pesan, String teksHapus, String teksBatal) {
        return tampilkan(pemilik, Jenis.BAHAYA, judul, pesan, teksHapus, teksBatal, true);
    }

    private static boolean tampilkan(
            Window pemilik,
            Jenis jenis,
            String judul,
            String pesan,
            String teksUtama,
            String teksBatal,
            boolean aksiBerbahaya
    ) {
        AtomicBoolean hasil = new AtomicBoolean(false);

        Stage dialog = new Stage(StageStyle.TRANSPARENT);
        dialog.initModality(Modality.APPLICATION_MODAL);
        if (pemilik != null) {
            dialog.initOwner(pemilik);
        }

        // Lencana ikon bulat di kiri atas
        StackPane wadahIkon = new StackPane();
        wadahIkon.setPrefSize(44, 44);
        wadahIkon.setMinSize(44, 44);
        wadahIkon.setMaxSize(44, 44);
        wadahIkon.setStyle("-fx-background-color: " + jenis.warnaLatar + "; -fx-background-radius: 22;");

        SVGPath ikon = new SVGPath();
        ikon.setContent(jenis.ikonSvg);
        ikon.setFill(Color.web(jenis.warnaUtama));
        wadahIkon.getChildren().add(ikon);

        VBox kolomTeks = new VBox(6);
        HBox.setHgrow(kolomTeks, Priority.ALWAYS);

        Label lblJudul = new Label(judul);
        lblJudul.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        lblJudul.setWrapText(true);

        Label lblPesan = new Label(pesan);
        lblPesan.setStyle("-fx-font-size: 13px; -fx-text-fill: #475569; -fx-line-spacing: 2;");
        lblPesan.setWrapText(true);

        kolomTeks.getChildren().addAll(lblJudul, lblPesan);

        HBox barisKonten = new HBox(14, wadahIkon, kolomTeks);
        barisKonten.setAlignment(Pos.TOP_LEFT);

        HBox barisTombol = new HBox(10);
        barisTombol.setAlignment(Pos.CENTER_RIGHT);

        if (teksBatal != null && !teksBatal.isBlank()) {
            Button btnBatal = new Button(teksBatal);
            btnBatal.getStyleClass().add("tombol-sekunder");
            btnBatal.setOnAction(e -> {
                hasil.set(false);
                dialog.close();
            });
            barisTombol.getChildren().add(btnBatal);
        }

        Button btnUtama = new Button(teksUtama);
        btnUtama.getStyleClass().add(aksiBerbahaya ? "tombol-bahaya" : "tombol-utama");
        btnUtama.setOnAction(e -> {
            hasil.set(true);
            dialog.close();
        });
        barisTombol.getChildren().add(btnUtama);

        VBox kartuDialog = new VBox(20, barisKonten, barisTombol);
        kartuDialog.setPadding(new Insets(22, 24, 20, 24));
        kartuDialog.setPrefWidth(420);
        kartuDialog.setMaxWidth(420);
        kartuDialog.setStyle(
                "-fx-background-color: #FFFFFF;"
                        + "-fx-background-radius: 16;"
                        + "-fx-border-color: #8EB69B;"
                        + "-fx-border-width: 1.5;"
                        + "-fx-border-radius: 16;"
        );
        kartuDialog.setEffect(new DropShadow(24, Color.rgb(5, 31, 32, 0.24)));

        // Pembungkus transparan agar bayangan kartu tidak terpotong tepi Stage
        StackPane pembungkus = new StackPane(kartuDialog);
        pembungkus.setPadding(new Insets(18));
        pembungkus.setStyle("-fx-background-color: transparent;");

        // Izinkan dialog digeser dengan mouse
        final double[] offset = new double[2];
        kartuDialog.setOnMousePressed(e -> {
            offset[0] = e.getSceneX();
            offset[1] = e.getSceneY();
        });
        kartuDialog.setOnMouseDragged(e -> {
            dialog.setX(e.getScreenX() - offset[0]);
            dialog.setY(e.getScreenY() - offset[1]);
        });

        Scene scene = new Scene(pembungkus);
        scene.setFill(Color.TRANSPARENT);
        URL cssUrl = DialogCakrana.class.getResource("/cakrana.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                hasil.set(false);
                dialog.close();
            } else if (e.getCode() == KeyCode.ENTER) {
                hasil.set(true);
                dialog.close();
            }
        });

        dialog.setScene(scene);
        dialog.sizeToScene();
        dialog.showAndWait();
        return hasil.get();
    }
}