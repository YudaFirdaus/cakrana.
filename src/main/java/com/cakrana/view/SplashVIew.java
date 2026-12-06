package com.cakrana.view;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.net.URL;

public class SplashVIew extends StackPane {

    private final Runnable onSelesai;
    private boolean sudahMulai = false;

    public SplashVIew() {
        this("Pengatur Aktivitas Harianmu", 2.2, () -> {});
    }

    public SplashVIew(Runnable onSelesai) {
        this("Pengatur Aktivitas Harianmu", 2.2, onSelesai);
    }

    public SplashVIew(String pesanStatus, double durasiDetik, Runnable onSelesai) {
        this.onSelesai = (onSelesai != null) ? onSelesai : () -> {};

        getStyleClass().add("latar-auth");

        Pane latarGambar = buatLatarGambar("/images/bg_splash.jpg");

        // Lapisan gelap tipis agar teks putih dan logo tetap kontras di atas pemandangan
        Region lapisanGelap = new Region();
        lapisanGelap.setStyle("-fx-background-color: rgba(10, 28, 27, 0.35);");

        VBox kontenTengah = new VBox(14);
        kontenTengah.setAlignment(Pos.CENTER);
        kontenTengah.setPadding(new Insets(32));
        kontenTengah.setOpacity(0);

        Node tampilanLogo = buatLogo("/images/logo.png", 128);

        Label judul = new Label("Cakrana");
        judul.setStyle("-fx-font-size: 38px; -fx-font-weight: bold; -fx-text-fill: white;");

        Label subjudul = new Label(pesanStatus);
        subjudul.setStyle("-fx-font-size: 15px; -fx-text-fill: rgba(255, 255, 255, 0.92);");

        ProgressIndicator indikatorMuat = new ProgressIndicator();
        indikatorMuat.setPrefSize(32, 32);
        indikatorMuat.setMaxSize(32, 32);
        indikatorMuat.setStyle("-fx-progress-color: white;");
        VBox.setMargin(indikatorMuat, new Insets(14, 0, 0, 0));

        kontenTengah.getChildren().addAll(tampilanLogo, judul, subjudul, indikatorMuat);
        getChildren().addAll(latarGambar, lapisanGelap, kontenTengah);

        sceneProperty().addListener((obs, sceneLama, sceneBaru) -> {
            if (sceneBaru != null && !sudahMulai) {
                sudahMulai = true;
                Platform.runLater(() -> {
                    FadeTransition muncul = new FadeTransition(Duration.millis(450), kontenTengah);
                    muncul.setFromValue(0.0);
                    muncul.setToValue(1.0);
                    muncul.play();

                    PauseTransition jeda = new PauseTransition(Duration.seconds(durasiDetik));
                    jeda.setOnFinished(e -> this.onSelesai.run());
                    jeda.play();
                });
            }
        });
    }

    public static Node buatLogo(String pathResource, double ukuran) {
        URL url = SplashVIew.class.getResource(pathResource);
        if (url != null) {
            Image gambar = new Image(url.toExternalForm());
            if (!gambar.isError()) {
                ImageView iv = new ImageView(gambar);
                iv.setFitWidth(ukuran);
                iv.setFitHeight(ukuran);
                iv.setPreserveRatio(true);
                iv.setSmooth(true);
                iv.setEffect(new DropShadow(18, Color.rgb(0, 0, 0, 0.35)));
                return iv;
            }
        }

        // Cadangan otomatis bila file logo.png belum disalin ke resources/images
        StackPane cadangan = new StackPane();
        cadangan.setPrefSize(ukuran * 0.7, ukuran * 0.7);
        cadangan.setMaxSize(ukuran * 0.7, ukuran * 0.7);
        cadangan.setStyle("-fx-background-color: rgba(255, 255, 255, 0.92); -fx-background-radius: 999;");
        Label huruf = new Label("C");
        huruf.setStyle("-fx-font-size: 38px; -fx-font-weight: bold; -fx-text-fill: #17AF5C;");
        cadangan.getChildren().add(huruf);
        return cadangan;
    }

    public static Pane buatLatarGambar(String pathResource) {
        URL url = SplashVIew.class.getResource(pathResource);
        Image gambar = (url != null) ? new Image(url.toExternalForm()) : null;

        Pane wadah = new Pane() {
            @Override
            protected void layoutChildren() {
                super.layoutChildren();
                if (getChildren().isEmpty() || gambar == null || gambar.isError()) return;

                ImageView iv = (ImageView) getChildren().get(0);
                double lebarArea = getWidth();
                double tinggiArea = getHeight();
                if (lebarArea <= 0 || tinggiArea <= 0) return;

                // Hitung skala cover agar gambar memenuhi layar tanpa terdistorsi
                double skala = Math.max(lebarArea / gambar.getWidth(), tinggiArea / gambar.getHeight());
                double lebarBaru = gambar.getWidth() * skala;
                double tinggiBaru = gambar.getHeight() * skala;

                iv.setFitWidth(lebarBaru);
                iv.setFitHeight(tinggiBaru);
                iv.setLayoutX((lebarArea - lebarBaru) / 2.0);
                iv.setLayoutY((tinggiArea - tinggiBaru) / 2.0);
            }
        };

        Rectangle pemotong = new Rectangle();
        pemotong.widthProperty().bind(wadah.widthProperty());
        pemotong.heightProperty().bind(wadah.heightProperty());
        wadah.setClip(pemotong);

        if (gambar != null && !gambar.isError()) {
            ImageView iv = new ImageView(gambar);
            iv.setPreserveRatio(true);
            iv.setSmooth(true);
            iv.setManaged(false);
            wadah.getChildren().add(iv);
        }

        return wadah;
    }
}