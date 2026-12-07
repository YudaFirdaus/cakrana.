package com.cakrana.view;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.net.URL;

public class SplashVIew extends StackPane {

    private static final double LEBAR_BAR = 260.0;
    private static final double TINGGI_BAR = 6.0;

    private final Runnable onSelesai;
    private boolean sudahMulai = false;

    public SplashVIew() {
        this("Memuat data...", 2.2, () -> {});
    }

    public SplashVIew(Runnable onSelesai) {
        this("Memuat data...", 2.2, onSelesai);
    }

    public SplashVIew(String pesanStatus, double durasiDetik, Runnable onSelesai) {
        this.onSelesai = (onSelesai != null) ? onSelesai : () -> {};

        setStyle("-fx-background-color: #FFFFFF;");

        BorderPane tataLetak = new BorderPane();

        VBox kontenTengah = new VBox(8); // wadah elemen utama di tengah layar
        kontenTengah.setAlignment(Pos.CENTER);
        kontenTengah.setPadding(new Insets(32));
        kontenTengah.setOpacity(0);

        Node tampilanLogo = buatLogoSplash("/images/logo.png", 120);
        VBox.setMargin(tampilanLogo, new Insets(0, 0, 6, 0));

        Label judul = new Label("Cakrana");
        judul.setStyle("-fx-font-size: 34px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");

        Label tagline = new Label("Roda tenaga hidupmu");
        tagline.setStyle("-fx-font-size: 14px; -fx-text-fill: #64748B;");

        // Garis indikator loading horizontal yang terisi progresif
        StackPane wadahBar = new StackPane();
        wadahBar.setAlignment(Pos.CENTER_LEFT);
        wadahBar.setPrefSize(LEBAR_BAR, TINGGI_BAR);
        wadahBar.setMaxSize(LEBAR_BAR, TINGGI_BAR);
        VBox.setMargin(wadahBar, new Insets(18, 0, 4, 0));

        Rectangle jalurBar = new Rectangle(LEBAR_BAR, TINGGI_BAR); // jalur latar batang loading
        jalurBar.setArcWidth(TINGGI_BAR);
        jalurBar.setArcHeight(TINGGI_BAR);
        jalurBar.setFill(Color.web("#DCFCE7"));

        Rectangle isiBar = new Rectangle(0, TINGGI_BAR); // batang hijau yang memanjang saat memuat
        isiBar.setArcWidth(TINGGI_BAR);
        isiBar.setArcHeight(TINGGI_BAR);
        isiBar.setFill(Color.web("#17AF5C"));

        wadahBar.getChildren().addAll(jalurBar, isiBar);

        String teksStatus = (pesanStatus == null || pesanStatus.isBlank()
                || "Pengatur Aktivitas Harianmu".equals(pesanStatus))
                ? "Memuat data..."
                : pesanStatus;
        Label lblStatus = new Label(teksStatus);
        lblStatus.setStyle("-fx-font-size: 12px; -fx-text-fill: #94A3B8;");

        kontenTengah.getChildren().addAll(tampilanLogo, judul, tagline, wadahBar, lblStatus);
        tataLetak.setCenter(kontenTengah);

        Label lblFooter = new Label("Made by Kelompok 4");
        lblFooter.setStyle("-fx-font-size: 12px; -fx-text-fill: #94A3B8;");
        lblFooter.setOpacity(0);
        BorderPane.setAlignment(lblFooter, Pos.CENTER);
        BorderPane.setMargin(lblFooter, new Insets(0, 0, 24, 0));
        tataLetak.setBottom(lblFooter);

        getChildren().add(tataLetak);

        sceneProperty().addListener((obs, sceneLama, sceneBaru) -> {
            if (sceneBaru != null && !sudahMulai) {
                sudahMulai = true;
                Platform.runLater(() -> {
                    FadeTransition munculKonten = new FadeTransition(Duration.millis(350), kontenTengah);
                    munculKonten.setFromValue(0.0);
                    munculKonten.setToValue(1.0);
                    munculKonten.play();

                    FadeTransition munculFooter = new FadeTransition(Duration.millis(350), lblFooter);
                    munculFooter.setFromValue(0.0);
                    munculFooter.setToValue(1.0);
                    munculFooter.play();

                    Timeline animasiBar = new Timeline(
                            new KeyFrame(Duration.ZERO, new KeyValue(isiBar.widthProperty(), 0.0)),
                            new KeyFrame(Duration.seconds(durasiDetik),
                                    new KeyValue(isiBar.widthProperty(), LEBAR_BAR, Interpolator.EASE_BOTH))
                    );
                    animasiBar.setOnFinished(e -> this.onSelesai.run());
                    animasiBar.play();
                });
            }
        });
    }

    private Node buatLogoSplash(String pathResource, double ukuran) {
        URL url = SplashVIew.class.getResource(pathResource);
        if (url != null) {
            Image gambar = new Image(url.toExternalForm());
            if (!gambar.isError()) {
                ImageView iv = new ImageView(gambar);
                iv.setFitWidth(ukuran);
                iv.setFitHeight(ukuran);
                iv.setPreserveRatio(true);
                iv.setSmooth(true);
                return iv;
            }
        }
        return buatLogo(pathResource, ukuran);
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