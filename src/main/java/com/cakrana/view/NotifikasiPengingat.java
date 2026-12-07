package com.cakrana.view;

import com.cakrana.core.DataManager;
import com.cakrana.core.PendengarPengingat;
import com.cakrana.model.Aktivitas;
import com.cakrana.model.Pengingat;
import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

import java.net.URL;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class NotifikasiPengingat implements PendengarPengingat {

    private static final DateTimeFormatter JAM = DateTimeFormatter.ofPattern("HH.mm");

    @Override
    public void berdering(Pengingat p) {
        DataManager.getInstance().simpan();

        if (DataManager.getInstance().getPengaturanPengingat().isBunyi()) {
            NotifikasiSistem.bunyi();
        }

        Aktivitas aktivitas = DataManager.getInstance().cari(p.getAktivitasId());
        String judul = (aktivitas != null) ? aktivitas.getNama() : "Pengingat " + p.getJenisAktivitas();

        String keterangan;
        if ("KEBIASAAN".equalsIgnoreCase(p.getJenisAktivitas()) && p.getJamKebiasaan() != null) {
            keterangan = "Pengingat kebiasaan pukul " + p.getJamKebiasaan().format(JAM);
        } else if (p.getAturan() != null) {
            keterangan = p.getAturan().deskripsi();
        } else {
            keterangan = "Jadwal pengingat aktif";
        }

        String jamSekarang = LocalTime.now().format(JAM);
        NotifikasiSistem.tampilkan("Cakrana", judul + " — " + keterangan);

        Platform.runLater(() -> tampilkanPopupKustom(judul, keterangan, jamSekarang));
    }

    private void tampilkanPopupKustom(String judul, String keterangan, String jamTampil) {
        Stage popup = new Stage(StageStyle.TRANSPARENT);
        popup.setAlwaysOnTop(true);

        URL urlLogo = getClass().getResource("/images/logo.png");
        if (urlLogo != null) {
            popup.getIcons().add(new Image(urlLogo.toExternalForm()));
        }

        StackPane wadahIkon = new StackPane();
        wadahIkon.setPrefSize(44, 44);
        wadahIkon.setMinSize(44, 44);
        wadahIkon.setMaxSize(44, 44);
        wadahIkon.setStyle(
                "-fx-background-color: #FEF3C7;"
                        + "-fx-background-radius: 12;"
                        + "-fx-border-color: #FDE68A;"
                        + "-fx-border-width: 1;"
                        + "-fx-border-radius: 12;"
        );

        if (urlLogo != null) {
            Image imgLogo = new Image(urlLogo.toExternalForm(), 26, 26, true, true);
            if (!imgLogo.isError()) {
                wadahIkon.getChildren().add(new ImageView(imgLogo));
            }
        }
        if (wadahIkon.getChildren().isEmpty()) {
            SVGPath lonceng = new SVGPath();
            lonceng.setContent("M12 22c1.1 0 2-.9 2-2h-4c0 1.1.9 2 2 2zm6-6v-5c0-3.07-1.63-5.64-4.5-6.32V4c0-.83-.67-1.5-1.5-1.5s-1.5.67-1.5 1.5v.68C7.64 5.36 6 7.92 6 11v5l-2 2v1h16v-1l-2-2z");
            lonceng.setFill(Color.web("#D97706"));
            wadahIkon.getChildren().add(lonceng);
        }

        HBox barisHeader = new HBox(8);
        barisHeader.setAlignment(Pos.CENTER_LEFT);

        Label lblAplikasi = new Label("PENGINGAT CAKRANA");
        lblAplikasi.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #B45309;");

        Region pendorongHeader = new Region();
        HBox.setHgrow(pendorongHeader, Priority.ALWAYS);

        Label lblWaktu = new Label(jamTampil);
        lblWaktu.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #92400E;");

        barisHeader.getChildren().addAll(lblAplikasi, pendorongHeader, lblWaktu);

        Label lblJudul = new Label(judul);
        lblJudul.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        lblJudul.setWrapText(true);

        Label lblKeterangan = new Label(keterangan);
        lblKeterangan.setStyle("-fx-font-size: 13px; -fx-text-fill: #475569;");
        lblKeterangan.setWrapText(true);

        Button btnTutup = new Button("Mengerti");
        btnTutup.setStyle(
                "-fx-background-color: #D97706;"
                        + "-fx-text-fill: #FFFFFF;"
                        + "-fx-font-size: 12px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-background-radius: 14;"
                        + "-fx-padding: 5 14;"
                        + "-fx-cursor: hand;"
        );
        btnTutup.setOnAction(e -> popup.close());

        HBox barisAksi = new HBox(btnTutup);
        barisAksi.setAlignment(Pos.CENTER_RIGHT);
        VBox.setMargin(barisAksi, new Insets(4, 0, 0, 0));

        VBox kolomKonten = new VBox(4, barisHeader, lblJudul, lblKeterangan, barisAksi);
        HBox.setHgrow(kolomKonten, Priority.ALWAYS);

        HBox kartuNotif = new HBox(12, wadahIkon, kolomKonten);
        kartuNotif.setAlignment(Pos.TOP_LEFT);
        kartuNotif.setPadding(new Insets(16, 18, 16, 16));
        kartuNotif.setPrefWidth(370);
        kartuNotif.setMaxWidth(370);
        kartuNotif.setStyle(
                "-fx-background-color: #FFFFFF;"
                        + "-fx-background-radius: 16;"
                        + "-fx-border-color: #F59E0B;"
                        + "-fx-border-width: 1.5;"
                        + "-fx-border-radius: 16;"
        );
        kartuNotif.setEffect(new DropShadow(22, Color.rgb(15, 23, 42, 0.22)));

        StackPane pembungkus = new StackPane(kartuNotif);
        pembungkus.setPadding(new Insets(14));
        pembungkus.setStyle("-fx-background-color: transparent;");
        pembungkus.setOpacity(0);

        final double[] offset = new double[2];
        kartuNotif.setOnMousePressed(e -> {
            offset[0] = e.getSceneX();
            offset[1] = e.getSceneY();
        });
        kartuNotif.setOnMouseDragged(e -> {
            popup.setX(e.getScreenX() - offset[0]);
            popup.setY(e.getScreenY() - offset[1]);
        });

        Scene scene = new Scene(pembungkus);
        scene.setFill(Color.TRANSPARENT);
        URL urlCss = getClass().getResource("/cakrana.css");
        if (urlCss != null) {
            scene.getStylesheets().add(urlCss.toExternalForm());
        }

        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE || e.getCode() == KeyCode.ENTER) {
                popup.close();
            }
        });

        popup.setScene(scene);
        popup.sizeToScene();

        Rectangle2D layar = Screen.getPrimary().getVisualBounds();
        popup.setX(layar.getMaxX() - 398 - 14);
        popup.setY(layar.getMaxY() - 165 - 14);

        popup.show();

        FadeTransition muncul = new FadeTransition(Duration.millis(260), pembungkus);
        muncul.setFromValue(0.0);
        muncul.setToValue(1.0);
        muncul.play();
    }
}